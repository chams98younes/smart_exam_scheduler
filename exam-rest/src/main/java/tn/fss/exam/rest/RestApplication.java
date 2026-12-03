package tn.fss.exam.rest;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Point d'entree JAX-RS. Toutes les ressources sont exposees sous /api
 * (ex : http://localhost:8080/exam-rest/api/rooms). Jersey est auto-enregistre par Tomcat 10
 * grace a l'annotation @ApplicationPath (pas de web.xml necessaire).
 */
@ApplicationPath("/api")
public class RestApplication extends ResourceConfig {
    public RestApplication() {
        packages("tn.fss.exam.rest");   // ressources, mappers d'exceptions, configuration JSON
        register(JacksonFeature.class); // echanges JSON
    }
}
