package com.skillmatch.specification;

import com.skillmatch.model.entity.OfertaLaboral;
import com.skillmatch.model.enums.EstadoOferta;
import com.skillmatch.model.enums.Modalidad;
import jakarta.persistence.criteria.Join;
import org.springframework.data.jpa.domain.Specification;

public class OfertaLaboralSpecification {

    public static Specification<OfertaLaboral> hasEstado(EstadoOferta estado) {
        return (root, query, cb) ->
                estado != null ? cb.equal(root.get("estado"), estado) : cb.conjunction();
    }

    public static Specification<OfertaLaboral> hasTituloContaining(String search) {
        return (root, query, cb) ->
                search != null && !search.isEmpty()
                        ? cb.like(cb.lower(root.get("titulo")), "%" + search.toLowerCase() + "%")
                        : cb.conjunction();
    }

    public static Specification<OfertaLaboral> hasModalidad(Modalidad modalidad) {
        return (root, query, cb) ->
                modalidad != null ? cb.equal(root.get("modalidad"), modalidad) : cb.conjunction();
    }

    public static Specification<OfertaLaboral> hasSalarioMinMax(Double salarioMin, Double salarioMax) {
        return (root, query, cb) -> {
            var predicate = cb.conjunction();
            if (salarioMin != null) {
                predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("salarioMin"), salarioMin));
            }
            if (salarioMax != null) {
                predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("salarioMax"), salarioMax));
            }
            return predicate;
        };
    }

    public static Specification<OfertaLaboral> hasHabilidadId(Long habilidadId) {
        return (root, query, cb) -> {
            if (habilidadId == null) return cb.conjunction();
            Join<?, ?> habilidades = root.join("habilidades");
            return cb.equal(habilidades.get("id"), habilidadId);
        };
    }
}
