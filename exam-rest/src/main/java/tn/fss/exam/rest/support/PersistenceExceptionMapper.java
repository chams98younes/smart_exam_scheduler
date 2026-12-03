package tn.fss.exam.rest.support;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.hibernate.exception.ConstraintViolationException;

/**
 * Contraintes de la base (doublon UNIQUE, cle etrangere, CHECK) -> 409 avec un message clair.
 * Garantit la coherence des donnees meme si une validation applicative a ete contournee.
 */
@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    @Override
    public Response toResponse(PersistenceException e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof ConstraintViolationException) {
                ErrorBody body = new ErrorBody(409, "Conflict",
                        "Operation refusee par la base : doublon ou ressource encore referencee par d'autres donnees");
                return Response.status(Response.Status.CONFLICT).type(MediaType.APPLICATION_JSON).entity(body).build();
            }
        }
        ErrorBody body = new ErrorBody(500, "Internal Server Error", "Erreur d'acces a la base de donnees");
        return Response.serverError().type(MediaType.APPLICATION_JSON).entity(body).build();
    }
}
