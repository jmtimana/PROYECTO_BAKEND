package com.skillmatch.service;

import com.skillmatch.dto.request.EvaluacionCreateRequest;
import com.skillmatch.dto.request.EvaluacionUpdateRequest;
import com.skillmatch.dto.response.EvaluacionDetailResponse;
import com.skillmatch.dto.response.EvaluacionResponse;
import com.skillmatch.dto.response.PreguntaResponse;
import com.skillmatch.dto.response.ResultadoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EvaluacionService {
    Page<EvaluacionResponse> getAllEvaluaciones(Pageable pageable);
    EvaluacionDetailResponse getEvaluacionById(Long id);
    EvaluacionResponse createEvaluacion(EvaluacionCreateRequest request, Long userId);
    EvaluacionResponse updateEvaluacion(Long id, EvaluacionUpdateRequest request);
    void deleteEvaluacion(Long id);
    ResultadoResponse iniciarEvaluacion(Long evaluacionId, Long userId);
    List<PreguntaResponse> getPreguntasByEvaluacion(Long evaluacionId);
}
