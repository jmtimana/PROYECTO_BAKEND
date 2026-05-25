package com.skillmatch.specification;

import com.skillmatch.model.entity.Evaluacion;
import com.skillmatch.model.enums.Dificultad;
import org.springframework.data.jpa.domain.Specification;

public class EvaluacionSpecification {

    public static Specification<Evaluacion> isActiva(Boolean activa) {
        return (root, query, cb) ->
                activa != null ? cb.equal(root.get("activa"), activa) : cb.conjunction();
    }

    public static Specification<Evaluacion> hasDificultad(Dificultad dificultad) {
        return (root, query, cb) ->
                dificultad != null ? cb.equal(root.get("dificultad"), dificultad) : cb.conjunction();
    }

    public static Specification<Evaluacion> hasTipo(String tipo) {
        return (root, query, cb) ->
                tipo != null && !tipo.isEmpty() ? cb.equal(root.get("tipo"), tipo) : cb.conjunction();
    }

    public static Specification<Evaluacion> hasTituloContaining(String search) {
        return (root, query, cb) ->
                search != null && !search.isEmpty()
                        ? cb.like(cb.lower(root.get("titulo")), "%" + search.toLowerCase() + "%")
                        : cb.conjunction();
    }
}
