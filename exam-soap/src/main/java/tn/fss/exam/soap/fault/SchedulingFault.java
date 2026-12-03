package tn.fss.exam.soap.fault;

import tn.fss.exam.soap.dto.FaultInfo;

/**
 * Base des exceptions metier du service SOAP. Chaque sous-classe annotee @WebFault est
 * convertie par le runtime JAX-WS en un SOAP Fault declare dans le WSDL (wsdl:fault).
 */
public abstract class SchedulingFault extends Exception {
    private final FaultInfo faultInfo;

    protected SchedulingFault(String message, FaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    protected SchedulingFault(String message, FaultInfo faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    /** Methode exigee par JAX-WS : renvoie le bean de detail du fault. */
    public FaultInfo getFaultInfo() {
        return faultInfo;
    }
}
