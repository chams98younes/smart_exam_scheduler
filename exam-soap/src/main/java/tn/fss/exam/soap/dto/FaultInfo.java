package tn.fss.exam.soap.dto;

import jakarta.xml.bind.annotation.*;
import java.util.ArrayList;
import java.util.List;

/** Detail structure transporte dans le element detail d'un SOAP Fault. */
@XmlRootElement(name = "faultInfo")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "FaultInfo", propOrder = {"code", "message", "conflicts"})
public class FaultInfo {

    @XmlElement(required = true)
    public String code;

    @XmlElement(required = true)
    public String message;

    @XmlElement(name = "conflict")
    public List<ConflictDto> conflicts = new ArrayList<>();

    public FaultInfo() { }

    public FaultInfo(String code, String message, List<ConflictDto> conflicts) {
        this.code = code;
        this.message = message;
        if (conflicts != null) {
            this.conflicts = conflicts;
        }
    }
}
