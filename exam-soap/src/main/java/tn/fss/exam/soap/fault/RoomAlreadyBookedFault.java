package tn.fss.exam.soap.fault;

import jakarta.xml.ws.WebFault;
import tn.fss.exam.soap.dto.FaultInfo;

/** Salle deja occupee sur ce creneau. */
@WebFault(name = "RoomAlreadyBookedFault", targetNamespace = "http://exam.fss.tn/scheduling")
public class RoomAlreadyBookedFault extends SchedulingFault {

    public RoomAlreadyBookedFault(String message, FaultInfo faultInfo) {
        super(message, faultInfo);
    }

    public RoomAlreadyBookedFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, faultInfo, cause);
    }
}
