package tn.fss.exam.soap.fault;

import jakarta.xml.ws.WebFault;
import tn.fss.exam.soap.dto.FaultInfo;

/** Enseignant deja affecte sur ce creneau. */
@WebFault(name = "TeacherBusyFault", targetNamespace = "http://exam.fss.tn/scheduling")
public class TeacherBusyFault extends SchedulingFault {

    public TeacherBusyFault(String message, FaultInfo faultInfo) {
        super(message, faultInfo);
    }

    public TeacherBusyFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, faultInfo, cause);
    }
}
