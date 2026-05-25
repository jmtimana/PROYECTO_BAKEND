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
        log.info("Creando notificación de score para userId={}", event.getUserId());
        notificationService.createNotification(
                event.getUserId(),
                "SCORE_UPDATE",
                "Tu score ha sido actualizado a: " + String.format("%.2f", event.getNuevoScore())
        );
    }

    @EventListener
    public void handleMatchCandidatoEmpresa(MatchCandidatoEmpresaEvent event) {
        log.info("Creando notificación de match para empresa userId={}", event.getEmpresaUserId());
        notificationService.createNotification(
                event.getEmpresaUserId(),
                "MATCH_FOUND",
                "Se encontraron " + event.getCandidatos().size() + " candidatos para tu oferta."
        );
    }
}
