package com.skillmatch.repository;

import com.skillmatch.model.entity.Resultado;
import com.skillmatch.model.enums.EstadoEvaluacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultadoRepository extends JpaRepository<Resultado, Long> {
    Optional<Resultado> findByEvaluacionIdAndUserId(Long evaluacionId, Long userId);
    Optional<Resultado> findByEvaluacionIdAndUserIdAndEstado(Long evaluacionId, Long userId, EstadoEvaluacion estado);
    Page<Resultado> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    List<Resultado> findByUserIdAndEstado(Long userId, EstadoEvaluacion estado);
    List<Resultado> findByEvaluacionId(Long evaluacionId);
    boolean existsByEvaluacionIdAndUserIdAndEstado(Long evaluacionId, Long userId, EstadoEvaluacion estado);
}
