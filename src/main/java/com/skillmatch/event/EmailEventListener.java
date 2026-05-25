package com.skillmatch.event;

import com.skillmatch.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailEventListener {

    private final EmailService emailService;

    @Async
    @EventListener
    public void handleUsuarioRegistrado(UsuarioRegistradoEvent event) {
        log.info("Sending welcome email to: {}", event.getEmail());
        emailService.sendWelcomeEmail(event.getEmail(), event.getNombre());
    }

    @Async
    @EventListener
    public void handleScoreCalculado(ScoreCalculadoEvent event) {
        log.info("Score calculated for userId={}: {}", event.getUserId(), event.getNuevoScore());
    }

    @Async
    @EventListener
    public void handleMatchCandidatoEmpresa(MatchCandidatoEmpresaEvent event) {
        log.info("Match found for offerId={}, candidates={}", event.getOfertaId(), event.getCandidatos().size());
    }

    @Async
    @EventListener
    public void handleNotificacionEmail(NotificacionEmailEvent event) {
        log.info("Email notification for: {} type: {}", event.getDestinatario(), event.getTipo());
        emailService.sendEmail(event.getDestinatario(), "SkillMatch Notification", "You have a new notification on SkillMatch Platform.");
    }
}
