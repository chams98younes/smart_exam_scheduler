package tn.fss.exam.rest.resource;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.exam.business.BusinessException;
import tn.fss.exam.business.SchedulingService;
import tn.fss.exam.business.SessionRequest;
import tn.fss.exam.dao.CrudDao;
import tn.fss.exam.model.ExamSession;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * /api/sessions : CRUD des seances d'examen. Contrairement aux ressources simples, creation et
 * modification passent par SchedulingService : les memes regles de conflit que le service SOAP s'appliquent.
 */
@Path("/sessions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SessionResource {

    /** Corps JSON attendu en POST/PUT : les ressources liees sont designees par leur identifiant. */
    public record SessionPayload(LocalDate examDate, LocalTime startTime, LocalTime endTime,
                                 Long roomId, Long teacherId, Long groupId, Long subjectId) {
        SessionRequest toRequest() {
            return new SessionRequest(examDate, startTime, endTime, roomId, teacherId, groupId, subjectId);
        }
    }

    private final SchedulingService scheduling = new SchedulingService();
    private final CrudDao<ExamSession> dao = new CrudDao<>(ExamSession.class);

    /** GET /api/sessions?groupId=1&date=2027-01-15  (filtres optionnels) */
    @GET
    public Response list(@QueryParam("groupId") Long groupId, @QueryParam("date") String date) {
        List<ExamSession> sessions = groupId != null ? scheduling.timetableForGroup(groupId) : scheduling.allSessions();
        if (date != null) {
            LocalDate d = LocalDate.parse(date);
            sessions = sessions.stream().filter(s -> s.getExamDate().equals(d)).toList();
        }
        return Response.ok(sessions).build();
    }

    @GET
    @Path("/{id}")
    public Response get(@PathParam("id") Long id) {
        ExamSession s = dao.findById(id).orElseThrow(() -> new BusinessException.NotFound("Seance", id));
        return Response.ok(s).build();
    }

    @POST
    public Response create(SessionPayload payload, @Context UriInfo uriInfo) {
        requireBody(payload);
        ExamSession created = scheduling.schedule(payload.toRequest());
        var location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
        return Response.created(location).entity(created).build();
    }

    /** POST /api/sessions/check : verifie un creneau sans l'enregistrer. 200 + liste des conflits (vide = libre). */
    @POST
    @Path("/check")
    public Response check(SessionPayload payload) {
        requireBody(payload);
        return Response.ok(scheduling.checkConflicts(payload.toRequest())).build();
    }

    @PUT
    @Path("/{id}")
    public Response update(@PathParam("id") Long id, SessionPayload payload) {
        requireBody(payload);
        dao.findById(id).orElseThrow(() -> new BusinessException.NotFound("Seance", id));
        return Response.ok(scheduling.reschedule(id, payload.toRequest())).build();
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") Long id) {
        if (!dao.delete(id)) {
            throw new BusinessException.NotFound("Seance", id);
        }
        return Response.noContent().build();
    }

    private static void requireBody(SessionPayload payload) {
        if (payload == null) {
            throw new BusinessException.InvalidRequest("Corps de requete manquant");
        }
    }
}
