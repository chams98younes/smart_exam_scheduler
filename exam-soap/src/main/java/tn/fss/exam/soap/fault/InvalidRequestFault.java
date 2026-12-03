package tn.fss.exam.soap.fault;

import jakarta.xml.ws.WebFault;
import tn.fss.exam.soap.dto.FaultInfo;

/** Requete invalide. */
@WebFault(name = "InvalidRequestFault", targetNamespace = "http://exam.fss.tn/scheduling")
public class InvalidRequestFault extends SchedulingFault {

    public InvalidRequestFault(String message, FaultInfo faultInfo) {
        super(message, faultInfo);
    }

    public InvalidRequestFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, faultInfo, cause);
    }
}
