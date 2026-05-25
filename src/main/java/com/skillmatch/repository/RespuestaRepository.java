package com.skillmatch.repository;

import com.skillmatch.model.entity.Respuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RespuestaRepository extends JpaRepository<Respuesta, Long> {
    List<Respuesta> findByEvaluacionIdAndUserId(Long evaluacionId, Long userId);
    Optional<Respuesta> findByPreguntaIdAndUserIdAndEvaluacionId(Long preguntaId, Long userId, Long evaluacionId);
    int countByEvaluacionIdAndUserIdAndEsCorrectaTrue(Long evaluacionId, Long userId);
    int countByEvaluacionIdAndUserId(Long evaluacionId, Long userId);
}
