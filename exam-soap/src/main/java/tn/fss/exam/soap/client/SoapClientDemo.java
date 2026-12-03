package tn.fss.exam.soap.client;

import jakarta.xml.ws.Service;
import tn.fss.exam.soap.ExamSchedulingService;
import tn.fss.exam.soap.dto.*;
import tn.fss.exam.soap.fault.SchedulingFault;

import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import javax.xml.namespace.QName;
import java.net.URL;

/**
 * Etape "consommation" du cycle de vie : un client cree un proxy a partir du WSDL publie, puis appelle
 * les operations comme de simples methodes Java. Le proxy serialise les appels en messages SOAP.
 *
 * Lancer le serveur (SoapPublisher) puis : java -cp exam-soap-1.0.0-jar-with-dependencies.jar
 *   tn.fss.exam.soap.client.SoapClientDemo [url-du-wsdl]
 */
public class SoapClientDemo {

    public static ExamSchedulingService connect(String wsdl) throws Exception {
        QName serviceName = new QName("http://exam.fss.tn/scheduling", "ExamSchedulingService");
        Service service = Service.create(new URL(wsdl), serviceName);
        return service.getPort(ExamSchedulingService.class);
    }

    public static void main(String[] args) throws Exception {
        String wsdl = args.length > 0 ? args[0] : "http://localhost:8081/exam/scheduling?wsdl";
        ExamSchedulingService port = connect(wsdl);
        DatatypeFactory f = DatatypeFactory.newInstance();
        int u = DatatypeConstants.FIELD_UNDEFINED;

        // 1. Creneau libre -> disponible
        SessionRequestDto free = request(f, u, 2027, 1, 20, 9, 11, 3, 1, 1, 3);
        CheckResultDto check = port.checkConflict(free);
        System.out.println("1. checkConflict (creneau libre) -> disponible = " + check.available);

        // 2. Planification reussie
        ExamSessionDto saved = port.scheduleExam(free);
        System.out.println("2. scheduleExam -> seance " + saved.id + " en " + saved.room.name);

        // 3. Meme salle, meme creneau -> SOAP Fault
        SessionRequestDto clash = request(f, u, 2027, 1, 20, 10, 12, 3, 2, 2, 2);
        try {
            port.scheduleExam(clash);
            System.out.println("3. (anormal) aucun fault leve");
        } catch (SchedulingFault fault) {
            System.out.println("3. SOAP Fault recu : " + fault.getClass().getSimpleName());
            fault.getFaultInfo().conflicts.forEach(c -> System.out.println("     - " + c.type + " : " + c.message));
        }

        // 4. Suggestion de salles libres pour un groupe de 35 etudiants
        System.out.println("4. suggestRooms (35 etudiants, 20/01/2027 10h-12h) :");
        port.suggestRooms(date(f, u, 2027, 1, 20), time(f, u, 10), time(f, u, 12), 35)
                .forEach(r -> System.out.println("     - " + r.name + " (" + r.capacity + " places)"));

        // 5. Emploi du temps XML d'un groupe
        TimetableDto tt = port.generateTimetable(1);
        System.out.println("5. generateTimetable -> " + tt.groupName + " : " + tt.sessions.size() + " seance(s)");
    }

    private static SessionRequestDto request(DatatypeFactory f, int u, int y, int m, int d, int h1, int h2,
                                             long room, long teacher, long group, long subject) {
        SessionRequestDto r = new SessionRequestDto();
        r.date = date(f, u, y, m, d);
        r.start = time(f, u, h1);
        r.end = time(f, u, h2);
        r.roomId = room;
        r.teacherId = teacher;
        r.groupId = group;
        r.subjectId = subject;
        return r;
    }

    private static XMLGregorianCalendar date(DatatypeFactory f, int u, int y, int m, int d) {
        return f.newXMLGregorianCalendarDate(y, m, d, u);
    }

    private static XMLGregorianCalendar time(DatatypeFactory f, int u, int h) {
        return f.newXMLGregorianCalendarTime(h, 0, 0, u);
    }
}
