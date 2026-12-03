package tn.fss.exam.rest.resource;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.exam.business.BusinessException;
import tn.fss.exam.dao.CrudDao;

import java.util.List;

/**
 * Logique CRUD commune des ressources simples (salles, enseignants, groupes, matieres).
 * Les sous-classes declarent les annotations JAX-RS (URI + verbes HTTP) et fournissent la validation.
 * Les codes de statut respectent les bonnes pratiques REST : 200, 201 + Location, 204, 400, 404, 409.
 */
public abstract class BaseResource<T> {
    private final CrudDao<T> dao;
    private final String label;

    protected BaseResource(Class<T> type, String label) {
        this.dao = new CrudDao<>(type);
        this.label = label;
    }

    protected abstract void setId(T entity, Long id);

    protected abstract Long getId(T entity);

    /** Leve BusinessException.InvalidRequest si l'entite recue est invalide. */
    protected abstract void validate(T entity);

    // ------------------------------------------------------------ operations CRUD
    protected Response doList() {
        List<T> all = dao.findAll();
        return Response.ok(all).build();
    }

    protected Response doGet(Long id) {
        T found = dao.findById(id).orElseThrow(() -> new BusinessException.NotFound(label, id));
        return Response.ok(found).build();
    }

    protected Response doCreate(T entity, UriInfo uriInfo) {
        require(entity != null, "Corps de requete manquant");
        validate(entity);
        setId(entity, null); // l'identifiant est toujours attribue par la base
        T created = dao.create(entity);
        var location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(getId(created))).build();
        return Response.created(location).entity(created).build();
    }

    protected Response doUpdate(Long id, T entity) {
        require(entity != null, "Corps de requete manquant");
        validate(entity);
        dao.findById(id).orElseThrow(() -> new BusinessException.NotFound(label, id));
        setId(entity, id);
        return Response.ok(dao.update(entity)).build();
    }

    protected Response doDelete(Long id) {
        if (!dao.delete(id)) {
            throw new BusinessException.NotFound(label, id);
        }
        return Response.noContent().build();
    }

    // ------------------------------------------------------------ aides de validation
    protected static void require(boolean condition, String message) {
        if (!condition) {
            throw new BusinessException.InvalidRequest(message);
        }
    }

    protected static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
