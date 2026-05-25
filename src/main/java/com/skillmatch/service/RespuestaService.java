package com.skillmatch.service;

import com.skillmatch.dto.request.RespuestaSubmitRequest;
import com.skillmatch.dto.response.RespuestaResponse;

public interface RespuestaService {
    RespuestaResponse submitRespuesta(RespuestaSubmitRequest request, Long userId);
}
