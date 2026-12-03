package tn.fss.exam.rest.support;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.exam.business.BusinessException;

/** Erreurs metier -> codes HTTP : 400 donnee invalide, 404 absente, 409 conflit de planning. */
@Provider
public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {

    @Override
    public Response toResponse(BusinessException e) {
        Response.Status status;
        ErrorBody body;
        if (e instanceof BusinessException.NotFound) {
            status = Response.Status.NOT_FOUND;
            body = new ErrorBody(404, "Not Found", e.getMessage());
        } else if (e instanceof BusinessException.ConflictFound c) {
            status = Response.Status.CONFLICT;
            body = new ErrorBody(409, "Conflict", e.getMessage(), c.getConflicts());
        } else {
            status = Response.Status.BAD_REQUEST;
            body = new ErrorBody(400, "Bad Request", e.getMessage());
        }
        return Response.status(status).type(MediaType.APPLICATION_JSON).entity(body).build();
    }
}
