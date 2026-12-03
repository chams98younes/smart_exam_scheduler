package tn.fss.exam.rest.support;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.time.format.DateTimeParseException;

/** Date ou heure mal formee dans un parametre de requete (ex : ?date=15/01/2027) -> 400. */
@Provider
public class ParseExceptionMapper implements ExceptionMapper<DateTimeParseException> {

    @Override
    public Response toResponse(DateTimeParseException e) {
        ErrorBody body = new ErrorBody(400, "Bad Request",
                "Format invalide '" + e.getParsedString() + "' : utiliser yyyy-MM-dd pour les dates et HH:mm pour les heures");
        return Response.status(Response.Status.BAD_REQUEST).type(MediaType.APPLICATION_JSON).entity(body).build();
    }
}
