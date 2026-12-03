package tn.fss.exam.soap.dto;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

/** Emploi du temps d'un groupe : document XML produit par JAXB (marshalling). */
@XmlRootElement(name = "timetable")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Timetable", propOrder = {"groupName", "sessions"})
public class TimetableDto {

    @XmlElement(required = true)
    public String groupName;

    @XmlElement(name = "session")
    public List<ExamSessionDto> sessions = new ArrayList<>();

    public TimetableDto() { }
}
