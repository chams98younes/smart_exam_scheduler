package tn.fss.exam.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.exam.model.StudentGroup;

/** /api/groups : CRUD des groupes d'etudiants. */
@Path("/groups")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GroupResource extends BaseResource<StudentGroup> {

    public GroupResource() {
        super(StudentGroup.class, "Groupe");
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
    public Response create(StudentGroup group, @Context UriInfo uriInfo) {
        return doCreate(group, uriInfo);
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, StudentGroup group) {
        return doUpdate(id, group);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        return doDelete(id);
    }

    @Override protected void setId(StudentGroup e, Long id) { e.setId(id); }

    @Override protected Long getId(StudentGroup e) { return e.getId(); }

    @Override
    protected void validate(StudentGroup g) {
        require(!blank(g.getName()), "Le nom du groupe est obligatoire");
        require(g.getName().length() <= 30, "Le nom du groupe ne doit pas depasser 30 caracteres");
        require(g.getSize() > 0, "L'effectif doit etre strictement positif");
    }
}
