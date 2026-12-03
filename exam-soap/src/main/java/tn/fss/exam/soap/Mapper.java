package tn.fss.exam.soap;

import tn.fss.exam.business.Conflict;
import tn.fss.exam.business.SessionRequest;
import tn.fss.exam.model.ExamSession;
import tn.fss.exam.model.Room;
import tn.fss.exam.soap.dto.ConflictDto;
import tn.fss.exam.soap.dto.ExamSessionDto;
import tn.fss.exam.soap.dto.RoomDto;
import tn.fss.exam.soap.dto.SessionRequestDto;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeConstants;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;
import java.time.LocalDate;
import java.time.LocalTime;

/** Conversions entre entites metier (java.time) et objets XML (XMLGregorianCalendar). */
final class Mapper {
    private static final DatatypeFactory DTF;

    static {
        try {
            DTF = DatatypeFactory.newInstance();
        } catch (DatatypeConfigurationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Mapper() { }

    static XMLGregorianCalendar xml(LocalDate d) {
        return DTF.newXMLGregorianCalendarDate(d.getYear(), d.getMonthValue(), d.getDayOfMonth(),
                DatatypeConstants.FIELD_UNDEFINED);
    }

    static XMLGregorianCalendar xml(LocalTime t) {
        return DTF.newXMLGregorianCalendarTime(t.getHour(), t.getMinute(), t.getSecond(),
                DatatypeConstants.FIELD_UNDEFINED);
    }

    static LocalDate date(XMLGregorianCalendar c) {
        return c == null ? null : LocalDate.of(c.getYear(), c.getMonth(), c.getDay());
    }

    static LocalTime time(XMLGregorianCalendar c) {
        return c == null ? null : LocalTime.of(c.getHour(), c.getMinute(), c.getSecond());
    }

    static SessionRequest toRequest(SessionRequestDto d) {
        if (d == null) {
            return null;
        }
        return new SessionRequest(date(d.date), time(d.start), time(d.end),
                d.roomId, d.teacherId, d.groupId, d.subjectId);
    }

    static RoomDto toDto(Room r) {
        return new RoomDto(r.getId(), r.getName(), r.getCapacity());
    }

    static ConflictDto toDto(Conflict c) {
        return new ConflictDto(c.type().name(), c.message(), c.otherSessionId());
    }

    static ExamSessionDto toDto(ExamSession s) {
        ExamSessionDto d = new ExamSessionDto();
        d.id = s.getId();
        d.date = xml(s.getExamDate());
        d.start = xml(s.getStartTime());
        d.end = xml(s.getEndTime());
        d.room = toDto(s.getRoom());
        d.teacherName = s.getTeacher().getFirstName() + " " + s.getTeacher().getLastName();
        d.groupName = s.getGroup().getName();
        d.subjectTitle = s.getSubject().getName();
        return d;
    }
}
