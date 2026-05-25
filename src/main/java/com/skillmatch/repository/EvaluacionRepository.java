package com.skillmatch.repository;

import com.skillmatch.model.entity.Evaluacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long>, JpaSpecificationExecutor<Evaluacion> {
    List<Evaluacion> findByActivaTrue();

    @Query("SELECT e FROM Evaluacion e JOIN e.habilidades h WHERE h.id = :habilidadId")
    List<Evaluacion> findByHabilidadId(Long habilidadId);

    @Query("SELECT e FROM Evaluacion e WHERE e.createdBy.id = :userId")
    List<Evaluacion> findByCreatedBy(Long userId);
}
