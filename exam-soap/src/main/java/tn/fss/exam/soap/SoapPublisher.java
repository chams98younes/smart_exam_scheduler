package tn.fss.exam.soap;

import jakarta.xml.ws.Endpoint;

/**
 * Etape "publication" du cycle de vie : lance un serveur HTTP embarque et expose le service.
 * Le WSDL est genere automatiquement et consultable sur  {ADDRESS}?wsdl  ; le XSD est importe
 * depuis  {ADDRESS}?xsd=1.
 *
 * Adresse par defaut : http://localhost:8081/exam/scheduling  (surchargeable : argument ou -Dsoap.address=...)
 */
public class SoapPublisher {

    public static final String DEFAULT_ADDRESS = "http://localhost:8081/exam/scheduling";

    public static void main(String[] args) {
        String address = args.length > 0 ? args[0] : System.getProperty("soap.address", DEFAULT_ADDRESS);
        Endpoint endpoint = Endpoint.publish(address, new ExamSchedulingServiceImpl());
        System.out.println("Service SOAP publie : " + address);
        System.out.println("  WSDL : " + address + "?wsdl");
        System.out.println("  XSD  : " + address + "?xsd=1");
        System.out.println("Ctrl+C pour arreter.");
        Runtime.getRuntime().addShutdownHook(new Thread(endpoint::stop));
    }
}
