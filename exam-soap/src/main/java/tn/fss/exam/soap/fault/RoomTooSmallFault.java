package tn.fss.exam.soap.fault;

import jakarta.xml.ws.WebFault;
import tn.fss.exam.soap.dto.FaultInfo;

/** Capacite de la salle insuffisante. */
@WebFault(name = "RoomTooSmallFault", targetNamespace = "http://exam.fss.tn/scheduling")
public class RoomTooSmallFault extends SchedulingFault {

    public RoomTooSmallFault(String message, FaultInfo faultInfo) {
        super(message, faultInfo);
    }

    public RoomTooSmallFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, faultInfo, cause);
    }
}
