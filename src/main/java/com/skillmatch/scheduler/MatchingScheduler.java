package com.skillmatch.scheduler;

import com.skillmatch.model.entity.OfertaLaboral;
import com.skillmatch.model.enums.EstadoOferta;
import com.skillmatch.repository.OfertaLaboralRepository;
import com.skillmatch.service.MatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MatchingScheduler {

    private final OfertaLaboralRepository ofertaLaboralRepository;
    private final MatchingService matchingService;

    @Scheduled(fixedDelay = 3600000)
    public void runMatching() {
        log.info("Starting candidate matching...");
        List<OfertaLaboral> activas = ofertaLaboralRepository.findByEstado(EstadoOferta.ACTIVA);
        activas.forEach(oferta -> {
            try {
                matchingService.calcularMatchAsync(oferta.getId());
            } catch (Exception e) {
                log.error("Error calculating match for offer {}: {}", oferta.getId(), e.getMessage());
            }
        });
        log.info("Matching completed for {} active offers", activas.size());
    }
}
