package com.skillmatch.service;

import com.skillmatch.dto.request.PreguntaCreateRequest;
import com.skillmatch.dto.request.PreguntaUpdateRequest;
import com.skillmatch.dto.response.PreguntaResponse;

public interface PreguntaService {
    PreguntaResponse createPregunta(Long evaluacionId, PreguntaCreateRequest request);
    PreguntaResponse updatePregunta(Long id, PreguntaUpdateRequest request);
    void deletePregunta(Long id);
}
