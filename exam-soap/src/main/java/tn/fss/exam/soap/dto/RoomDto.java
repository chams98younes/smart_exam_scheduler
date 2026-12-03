package tn.fss.exam.soap.dto;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "room")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Room", propOrder = {"name", "capacity"})
public class RoomDto {

    @XmlAttribute(required = true)
    public long id;

    @XmlElement(required = true)
    public String name;

    public int capacity;

    public RoomDto() { }

    public RoomDto(long id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }
}
