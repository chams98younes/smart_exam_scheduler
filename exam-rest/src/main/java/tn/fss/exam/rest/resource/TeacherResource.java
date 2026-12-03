package tn.fss.exam.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.exam.model.Teacher;

/** /api/teachers : CRUD des enseignants. */
@Path("/teachers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TeacherResource extends BaseResource<Teacher> {

    public TeacherResource() {
        super(Teacher.class, "Enseignant");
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
    public Response create(Teacher teacher, @Context UriInfo uriInfo) {
        return doCreate(teacher, uriInfo);
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Teacher teacher) {
        return doUpdate(id, teacher);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        return doDelete(id);
    }

    @Override protected void setId(Teacher e, Long id) { e.setId(id); }

    @Override protected Long getId(Teacher e) { return e.getId(); }

    @Override
    protected void validate(Teacher t) {
        require(!blank(t.getFirstName()), "Le prenom est obligatoire");
        require(!blank(t.getLastName()), "Le nom est obligatoire");
        require(!blank(t.getEmail()) && t.getEmail().matches("[^@\\s]+@[^@\\s]+\\.[A-Za-z]{2,}"),
                "Adresse e-mail invalide");
    }
}
