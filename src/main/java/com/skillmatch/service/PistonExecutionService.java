package com.skillmatch.service;

import java.util.Map;

public interface PistonExecutionService {
    void ejecutarAsync(Long respuestaId);
    Map<String, Object> ejecutar(String codigo, String lenguaje, String stdin);
}
