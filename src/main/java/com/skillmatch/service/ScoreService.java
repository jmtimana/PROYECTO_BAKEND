package com.skillmatch.service;

import com.skillmatch.dto.response.ScoreResponse;

public interface ScoreService {
    ScoreResponse calcular(Long resultadoId);
    ScoreResponse recalcular(Long userId);
    Double calcularSkillMatchScore(Long userId);
}
