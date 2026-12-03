package tn.fss.exam.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.exam.business.SchedulingService;
import tn.fss.exam.model.Room;

import java.time.LocalDate;
import java.time.LocalTime;

/** /api/rooms : CRUD des salles + recherche de salles libres. */
@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class RoomResource extends BaseResource<Room> {

    private final SchedulingService scheduling = new SchedulingService();

    public RoomResource() {
        super(Room.class, "Salle");
    }

    @GET
    public Response list() {
        return doList();
    }

    /** GET /api/rooms/available?date=2027-01-20&start=09:00&end=11:00&groupSize=35 */
    @GET
    @Path("/available")
    public Response available(@QueryParam("date") String date, @QueryParam("start") String start,
                              @QueryParam("end") String end, @QueryParam("groupSize") @DefaultValue("1") int groupSize) {
        return Response.ok(scheduling.suggestFreeRooms(
                date == null ? null : LocalDate.parse(date),
                start == null ? null : LocalTime.parse(start),
                end == null ? null : LocalTime.parse(end),
                groupSize)).build();
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        return doGet(id);
    }

    @POST
    public Response create(Room room, @Context UriInfo uriInfo) {
        return doCreate(room, uriInfo);
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, Room room) {
        return doUpdate(id, room);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        return doDelete(id);
    }

    @Override protected void setId(Room e, Long id) { e.setId(id); }

    @Override protected Long getId(Room e) { return e.getId(); }

    @Override
    protected void validate(Room r) {
        require(!blank(r.getName()), "Le nom de la salle est obligatoire");
        require(r.getName().length() <= 50, "Le nom de la salle ne doit pas depasser 50 caracteres");
        require(r.getCapacity() > 0, "La capacite doit etre strictement positive");
    }
}
