package com.skillmatch.service;

import java.util.List;
import java.util.Map;

public interface MatchingService {
    void calcularMatchAsync(Long ofertaId);
    List<Map<String, Object>> calcularMatch(Long ofertaId);
}
