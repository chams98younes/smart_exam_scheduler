package tn.fss.exam.soap.dto;

import jakarta.xml.bind.annotation.*;

/** Un conflit : type (ROOM_BUSY, TEACHER_BUSY, GROUP_BUSY, ROOM_TOO_SMALL) + message lisible. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Conflict", propOrder = {"type", "message", "otherSessionId"})
public class ConflictDto {

    @XmlElement(required = true)
    public String type;

    @XmlElement(required = true)
    public String message;

    @XmlElement(nillable = true)
    public Long otherSessionId;

    public ConflictDto() { }

    public ConflictDto(String type, String message, Long otherSessionId) {
        this.type = type;
        this.message = message;
        this.otherSessionId = otherSessionId;
    }
}
