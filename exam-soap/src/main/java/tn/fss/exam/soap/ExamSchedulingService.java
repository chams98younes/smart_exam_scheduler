package tn.fss.exam.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import jakarta.jws.soap.SOAPBinding;
import tn.fss.exam.soap.dto.CheckResultDto;
import tn.fss.exam.soap.dto.ExamSessionDto;
import tn.fss.exam.soap.dto.RoomDto;
import tn.fss.exam.soap.dto.SessionRequestDto;
import tn.fss.exam.soap.dto.TimetableDto;
import tn.fss.exam.soap.fault.*;

import javax.xml.datatype.XMLGregorianCalendar;
import java.util.List;

/**
 * Contrat du service SOAP (SEI - Service Endpoint Interface).
 * Les annotations @WebService / @WebMethod / @WebParam sont a l'origine du WSDL genere
 * (portType, operations, messages) ; les exceptions @WebFault deviennent des wsdl:fault.
 */
@WebService(name = "ExamSchedulingPort", targetNamespace = "http://exam.fss.tn/scheduling")
@SOAPBinding(style = SOAPBinding.Style.DOCUMENT, use = SOAPBinding.Use.LITERAL,
        parameterStyle = SOAPBinding.ParameterStyle.WRAPPED)
public interface ExamSchedulingService {

    /** Verifie un creneau sans l'enregistrer : renvoie la liste des conflits (vide = disponible). */
    @WebMethod(operationName = "checkConflict")
    @WebResult(name = "checkResult")
    CheckResultDto checkConflict(@WebParam(name = "request") SessionRequestDto request)
            throws InvalidRequestFault, ResourceNotFoundFault;

    /** Planifie un examen. Leve un SOAP Fault en cas de conflit, de donnee invalide ou de reference absente. */
    @WebMethod(operationName = "scheduleExam")
    @WebResult(name = "examSession")
    ExamSessionDto scheduleExam(@WebParam(name = "request") SessionRequestDto request)
            throws RoomAlreadyBookedFault, TeacherBusyFault, GroupConflictFault, RoomTooSmallFault,
            InvalidRequestFault, ResourceNotFoundFault;

    /** Emploi du temps d'un groupe, renvoye comme document XML (JAXB). */
    @WebMethod(operationName = "generateTimetable")
    @WebResult(name = "timetable")
    TimetableDto generateTimetable(@WebParam(name = "groupId") long groupId)
            throws ResourceNotFoundFault;

    /** Valeur ajoutee : salles libres et assez grandes sur un creneau, de la plus petite a la plus grande. */
    @WebMethod(operationName = "suggestRooms")
    @WebResult(name = "room")
    List<RoomDto> suggestRooms(@WebParam(name = "date") XMLGregorianCalendar date,
                               @WebParam(name = "start") XMLGregorianCalendar start,
                               @WebParam(name = "end") XMLGregorianCalendar end,
                               @WebParam(name = "groupSize") int groupSize)
            throws InvalidRequestFault;
}
