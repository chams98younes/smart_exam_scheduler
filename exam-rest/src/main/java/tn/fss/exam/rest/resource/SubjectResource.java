package tn.fss.exam.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.exam.model.Subject;

/** /api/subjects : CRUD des matieres. */
@Path("/subjects")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubjectResource extends BaseResource<Subject> {

    public SubjectResource() {
        super(Subject.class, "Matiere");
    }

    @GET
    public Response list() {
        return doList();
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        return doGet(id);
    }

    @POST
    public Response create(Subject subject, @Context UriInfo uriInfo) {
        return doCreate(subject, uriInfo);
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Subject subject) {
        return doUpdate(id, subject);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        return doDelete(id);
    }

    @Override protected void setId(Subject e, Long id) { e.setId(id); }

    @Override protected Long getId(Subject e) { return e.getId(); }

    @Override
    protected void validate(Subject s) {
        require(!blank(s.getCode()) && s.getCode().matches("[A-Z0-9]{2,20}"),
                "Le code doit contenir 2 a 20 lettres majuscules ou chiffres");
        require(!blank(s.getName()), "L'intitule de la matiere est obligatoire");
    }
}
