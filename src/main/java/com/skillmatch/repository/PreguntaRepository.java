package com.skillmatch.repository;

import com.skillmatch.model.entity.Pregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {
    List<Pregunta> findByEvaluacionIdOrderByOrdenAsc(Long evaluacionId);
    int countByEvaluacionId(Long evaluacionId);
}
