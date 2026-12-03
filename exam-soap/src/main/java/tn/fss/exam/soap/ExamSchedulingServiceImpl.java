package tn.fss.exam.soap;

import jakarta.jws.WebService;
import tn.fss.exam.business.BusinessException;
import tn.fss.exam.business.Conflict;
import tn.fss.exam.business.SchedulingService;
import tn.fss.exam.model.ExamSession;
import tn.fss.exam.soap.dto.*;
import tn.fss.exam.soap.fault.*;

import javax.xml.datatype.XMLGregorianCalendar;
import java.util.List;

/**
 * Implementation du service. Delegue a la couche metier (SchedulingService) puis traduit les
 * exceptions metier en SOAP Faults : le client recoit une erreur typee, pas une stack trace.
 */
@WebService(endpointInterface = "tn.fss.exam.soap.ExamSchedulingService",
        serviceName = "ExamSchedulingService",
        portName = "ExamSchedulingPort",
        targetNamespace = "http://exam.fss.tn/scheduling")
public class ExamSchedulingServiceImpl implements ExamSchedulingService {

    private final SchedulingService business = new SchedulingService();

    @Override
    public CheckResultDto checkConflict(SessionRequestDto request)
            throws InvalidRequestFault, ResourceNotFoundFault {
        try {
            List<Conflict> conflicts = business.checkConflicts(Mapper.toRequest(request));
            CheckResultDto result = new CheckResultDto();
            result.available = conflicts.isEmpty();
            conflicts.forEach(c -> result.conflicts.add(Mapper.toDto(c)));
            return result;
        } catch (BusinessException.InvalidRequest e) {
            throw new InvalidRequestFault(e.getMessage(), info("INVALID_REQUEST", e));
        } catch (BusinessException.NotFound e) {
            throw new ResourceNotFoundFault(e.getMessage(), info("NOT_FOUND", e));
        }
    }

    @Override
    public ExamSessionDto scheduleExam(SessionRequestDto request)
            throws RoomAlreadyBookedFault, TeacherBusyFault, GroupConflictFault, RoomTooSmallFault,
            InvalidRequestFault, ResourceNotFoundFault {
        try {
            ExamSession saved = business.schedule(Mapper.toRequest(request));
            return Mapper.toDto(saved);
        } catch (BusinessException.InvalidRequest e) {
            throw new InvalidRequestFault(e.getMessage(), info("INVALID_REQUEST", e));
        } catch (BusinessException.NotFound e) {
            throw new ResourceNotFoundFault(e.getMessage(), info("NOT_FOUND", e));
        } catch (BusinessException.ConflictFound e) {
            throwConflictFault(e);
            return null; // inatteignable
        }
    }

    @Override
    public TimetableDto generateTimetable(long groupId) throws ResourceNotFoundFault {
        try {
            List<ExamSession> sessions = business.timetableForGroup(groupId);
            TimetableDto dto = new TimetableDto();
            dto.groupName = sessions.isEmpty() ? "groupe " + groupId : sessions.get(0).getGroup().getName();
            sessions.forEach(s -> dto.sessions.add(Mapper.toDto(s)));
            return dto;
        } catch (BusinessException.NotFound e) {
            throw new ResourceNotFoundFault(e.getMessage(), info("NOT_FOUND", e));
        }
    }

    @Override
    public List<RoomDto> suggestRooms(XMLGregorianCalendar date, XMLGregorianCalendar start,
                                      XMLGregorianCalendar end, int groupSize) throws InvalidRequestFault {
        try {
            return business.suggestFreeRooms(Mapper.date(date), Mapper.time(start), Mapper.time(end), groupSize)
                    .stream().map(Mapper::toDto).toList();
        } catch (BusinessException.InvalidRequest e) {
            throw new InvalidRequestFault(e.getMessage(), info("INVALID_REQUEST", e));
        }
    }

    // ------------------------------------------------------------------ traduction des conflits en faults
    /** Le fault leve est celui du conflit le plus prioritaire ; tous les conflits sont dans le detail. */
    private void throwConflictFault(BusinessException.ConflictFound e) throws RoomAlreadyBookedFault,
            TeacherBusyFault, GroupConflictFault, RoomTooSmallFault {
        List<ConflictDto> all = e.getConflicts().stream().map(Mapper::toDto).toList();
        FaultInfo detail = new FaultInfo("CONFLICT", e.getMessage(), new java.util.ArrayList<>(all));
        if (has(e, Conflict.Type.ROOM_BUSY)) {
            throw new RoomAlreadyBookedFault(e.getMessage(), detail);
        }
        if (has(e, Conflict.Type.TEACHER_BUSY)) {
            throw new TeacherBusyFault(e.getMessage(), detail);
        }
        if (has(e, Conflict.Type.GROUP_BUSY)) {
            throw new GroupConflictFault(e.getMessage(), detail);
        }
        throw new RoomTooSmallFault(e.getMessage(), detail);
    }

    private static boolean has(BusinessException.ConflictFound e, Conflict.Type type) {
        return e.getConflicts().stream().anyMatch(c -> c.type() == type);
    }

    private static FaultInfo info(String code, BusinessException e) {
        return new FaultInfo(code, e.getMessage(), null);
    }
}
