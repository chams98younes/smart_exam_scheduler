package tn.fss.exam.soap.fault;

import jakarta.xml.ws.WebFault;
import tn.fss.exam.soap.dto.FaultInfo;

/** Ressource introuvable. */
@WebFault(name = "ResourceNotFoundFault", targetNamespace = "http://exam.fss.tn/scheduling")
public class ResourceNotFoundFault extends SchedulingFault {

    public ResourceNotFoundFault(String message, FaultInfo faultInfo) {
        super(message, faultInfo);
    }

    public ResourceNotFoundFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, faultInfo, cause);
    }
}
