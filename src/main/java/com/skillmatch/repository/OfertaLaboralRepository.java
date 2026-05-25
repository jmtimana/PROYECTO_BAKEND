package com.skillmatch.repository;

import com.skillmatch.model.entity.OfertaLaboral;
import com.skillmatch.model.enums.EstadoOferta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfertaLaboralRepository extends JpaRepository<OfertaLaboral, Long>, JpaSpecificationExecutor<OfertaLaboral> {
    List<OfertaLaboral> findByEstado(EstadoOferta estado);

    @Query("SELECT o FROM OfertaLaboral o WHERE o.empresaUser.id = :empresaUserId")
    List<OfertaLaboral> findByEmpresaUserId(Long empresaUserId);

    List<OfertaLaboral> findByEstadoAndTituloContainingIgnoreCase(EstadoOferta estado, String titulo);
}
