package tn.fss.exam.soap.dto;

import jakarta.xml.bind.annotation.*;
import javax.xml.datatype.XMLGregorianCalendar;

/** Seance d'examen telle qu'elle est renvoyee aux clients SOAP. */
@XmlRootElement(name = "examSession")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ExamSession",
        propOrder = {"date", "start", "end", "room", "teacherName", "groupName", "subjectTitle"})
public class ExamSessionDto {

    @XmlAttribute(required = true)
    public long id;

    @XmlElement(required = true)
    @XmlSchemaType(name = "date")
    public XMLGregorianCalendar date;

    @XmlElement(required = true)
    @XmlSchemaType(name = "time")
    public XMLGregorianCalendar start;

    @XmlElement(required = true)
    @XmlSchemaType(name = "time")
    public XMLGregorianCalendar end;

    @XmlElement(required = true)
    public RoomDto room;

    @XmlElement(required = true)
    public String teacherName;

    @XmlElement(required = true)
    public String groupName;

    @XmlElement(required = true)
    public String subjectTitle;

    public ExamSessionDto() { }
}
