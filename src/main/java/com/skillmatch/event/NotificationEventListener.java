package com.skillmatch.event;

import com.skillmatch.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationEventListener {

    private final NotificationService notificationService;

    @EventListener
    public void handleScoreCalculado(ScoreCalculadoEvent event) {
        log.info("Creating score notification for userId={}", event.getUserId());
        notificationService.createNotification(
                event.getUserId(),
                "SCORE_UPDATE",
                "Your score has been updated to: " + String.format("%.2f", event.getNuevoScore())
        );
    }

    @EventListener
    public void handleMatchCandidatoEmpresa(MatchCandidatoEmpresaEvent event) {
        log.info("Creating match notification for company userId={}", event.getEmpresaUserId());
        notificationService.createNotification(
                event.getEmpresaUserId(),
                "MATCH_FOUND",
                event.getCandidatos().size() + " candidates found for your offer."
        );
    }
}
