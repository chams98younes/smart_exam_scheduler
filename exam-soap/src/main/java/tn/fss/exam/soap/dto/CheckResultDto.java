package tn.fss.exam.soap.dto;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

/** Resultat de checkConflict : disponible ou liste des conflits. */
@XmlRootElement(name = "checkResult")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CheckResult", propOrder = {"available", "conflicts"})
public class CheckResultDto {

    public boolean available;

    @XmlElement(name = "conflict")
    public List<ConflictDto> conflicts = new ArrayList<>();

    public CheckResultDto() { }
}
