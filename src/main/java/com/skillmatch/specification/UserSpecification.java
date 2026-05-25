package com.skillmatch.specification;

import com.skillmatch.model.entity.User;
import com.skillmatch.model.enums.TipoUsuario;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static Specification<User> hasTipo(TipoUsuario tipo) {
        return (root, query, cb) ->
                tipo != null ? cb.equal(root.get("tipo"), tipo) : cb.conjunction();
    }

    public static Specification<User> hasScoreGreaterThanEqual(Double scoreMin) {
        return (root, query, cb) ->
                scoreMin != null ? cb.greaterThanOrEqualTo(root.get("skillMatchScore"), scoreMin) : cb.conjunction();
    }

    public static Specification<User> hasScoreLessThanEqual(Double scoreMax) {
        return (root, query, cb) ->
                scoreMax != null ? cb.lessThanOrEqualTo(root.get("skillMatchScore"), scoreMax) : cb.conjunction();
    }

    public static Specification<User> hasHabilidadId(Long habilidadId) {
        return (root, query, cb) -> {
            if (habilidadId == null) return cb.conjunction();
            Join<?, ?> habilidades = root.join("habilidades");
            return cb.equal(habilidades.get("id"), habilidadId);
        };
    }
}
