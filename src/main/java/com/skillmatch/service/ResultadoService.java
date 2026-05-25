package com.skillmatch.service;

import com.skillmatch.dto.response.ResultadoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ResultadoService {
    Page<ResultadoResponse> getMisResultados(Long userId, Pageable pageable);
    ResultadoResponse getResultadoById(Long id, Long userId);
    ResultadoResponse verificarCompletitud(Long evaluacionId, Long userId);
}
