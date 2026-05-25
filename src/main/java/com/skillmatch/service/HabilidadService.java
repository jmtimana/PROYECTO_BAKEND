package com.skillmatch.service;

import com.skillmatch.dto.request.HabilidadCreateRequest;
import com.skillmatch.dto.response.HabilidadResponse;

import java.util.List;

public interface HabilidadService {
    List<HabilidadResponse> getAllHabilidades();
    HabilidadResponse createHabilidad(HabilidadCreateRequest request);
    void deleteHabilidad(Long id);
}
