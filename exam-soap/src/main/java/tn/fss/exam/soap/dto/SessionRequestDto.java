package tn.fss.exam.soap.dto;

import jakarta.xml.bind.annotation.*;
import javax.xml.datatype.XMLGregorianCalendar;

/** Demande de planification d'une seance (entree des operations checkConflict / scheduleExam). */
@XmlRootElement(name = "sessionRequest")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SessionRequest",
        propOrder = {"date", "start", "end", "roomId", "teacherId", "groupId", "subjectId"})
public class SessionRequestDto {

    @XmlElement(required = true)
    @XmlSchemaType(name = "date")
    public XMLGregorianCalendar date;

    @XmlElement(required = true)
    @XmlSchemaType(name = "time")
    public XMLGregorianCalendar start;

    @XmlElement(required = true)
    @XmlSchemaType(name = "time")
    public XMLGregorianCalendar end;

    public long roomId;
    public long teacherId;
    public long groupId;
    public long subjectId;

    public SessionRequestDto() { }
}
