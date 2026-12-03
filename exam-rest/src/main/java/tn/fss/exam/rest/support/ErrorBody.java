package tn.fss.exam.rest.support;

import tn.fss.exam.business.Conflict;

import java.util.List;

/** Corps JSON uniforme de toutes les erreurs : {"status":409,"error":"Conflict","message":"...","conflicts":[...]}. */
public record ErrorBody(int status, String error, String message, List<Conflict> conflicts) {

    public ErrorBody(int status, String error, String message) {
        this(status, error, message, List.of());
    }
}
