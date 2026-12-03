package tn.fss.exam.xml;

import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstration A1 : XML bien forme (JAXP/DOM), validation XSD et requetes XPath.
 * Lancement : java -cp exam-xml/target/classes tn.fss.exam.xml.XmlDemo
 */
public class XmlDemo {

    /** Valide un document par rapport a timetable.xsd et renvoie la liste des erreurs (vide = valide). */
    public static List<String> validate(String xmlResource) throws Exception {
        SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema;
        try (InputStream xsd = XmlDemo.class.getResourceAsStream("/timetable.xsd")) {
            schema = sf.newSchema(new StreamSource(xsd));
        }
        List<String> errors = new ArrayList<>();
        Validator validator = schema.newValidator();
        validator.setErrorHandler(new ErrorHandler() {
            public void warning(SAXParseException e) { errors.add("WARNING ligne " + e.getLineNumber() + " : " + e.getMessage()); }
            public void error(SAXParseException e) { errors.add("ERREUR  ligne " + e.getLineNumber() + " : " + e.getMessage()); }
            public void fatalError(SAXParseException e) throws SAXParseException { throw e; }
        });
        try (InputStream xml = XmlDemo.class.getResourceAsStream(xmlResource)) {
            validator.validate(new StreamSource(xml));
        }
        return errors;
    }

    /** Charge le document (verifie qu'il est bien forme). */
    public static Document parse(String xmlResource) throws Exception {
        DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
        dbf.setNamespaceAware(true);
        DocumentBuilder db = dbf.newDocumentBuilder();
        try (InputStream xml = XmlDemo.class.getResourceAsStream(xmlResource)) {
            return db.parse(xml);
        }
    }

    /** Evalue une expression XPath renvoyant un ensemble de noeuds et affiche leur valeur textuelle. */
    static void query(XPath xp, Document doc, String title, String expr) throws Exception {
        System.out.println("\nXPath : " + title);
        System.out.println("  " + expr);
        NodeList nodes = (NodeList) xp.evaluate(expr, doc, XPathConstants.NODESET);
        if (nodes.getLength() == 0) {
            System.out.println("  -> (aucun resultat)");
        }
        for (int i = 0; i < nodes.getLength(); i++) {
            Node n = nodes.item(i);
            String text = n.getTextContent().trim().replaceAll("\\s+", " ");
            System.out.println("  -> " + text);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== 1. Document bien forme + validation XSD ===");
        List<String> ok = validate("/timetable.xml");
        System.out.println("timetable.xml : " + (ok.isEmpty() ? "VALIDE" : "INVALIDE " + ok));

        List<String> ko = validate("/timetable-invalid.xml");
        System.out.println("timetable-invalid.xml : " + (ko.isEmpty() ? "VALIDE (anormal)" : ko.size() + " erreur(s)"));
        ko.forEach(e -> System.out.println("   " + e));

        System.out.println("\n=== 2. Requetes XPath ===");
        Document doc = parse("/timetable.xml");
        XPath xp = XPathFactory.newInstance().newXPath();

        query(xp, doc, "Matieres des examens du groupe LSI3",
                "//session[group/name='LSI3']/subject/title");
        query(xp, doc, "Salles utilisees le 15 janvier 2027",
                "//session[date='2027-01-15']/room/name");
        query(xp, doc, "Seances surveillees par Hela Hakim",
                "//session[teacher/lastName='Hakim']/subject/code");
        query(xp, doc, "Salles de plus de 100 places",
                "//session/room[capacity > 100]/name");
        query(xp, doc, "Groupes ayant un examen avant 10h",
                "//session[number(substring(start, 1, 2)) < 10]/group/name");

        Double total = (Double) xp.evaluate("count(//session)", doc, XPathConstants.NUMBER);
        Double students = (Double) xp.evaluate("sum(//session/group/size)", doc, XPathConstants.NUMBER);
        System.out.println("\nNombre de seances : " + total.intValue());
        System.out.println("Total d'etudiants convoques : " + students.intValue());
    }
}
