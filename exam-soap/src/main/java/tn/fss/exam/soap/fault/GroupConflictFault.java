package tn.fss.exam.soap.fault;

import jakarta.xml.ws.WebFault;
import tn.fss.exam.soap.dto.FaultInfo;

/** Le groupe a deja un examen sur ce creneau. */
@WebFault(name = "GroupConflictFault", targetNamespace = "http://exam.fss.tn/scheduling")
public class GroupConflictFault extends SchedulingFault {

    public GroupConflictFault(String message, FaultInfo faultInfo) {
        super(message, faultInfo);
    }

    public GroupConflictFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, faultInfo, cause);
    }
}
