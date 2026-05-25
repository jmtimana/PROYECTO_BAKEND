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
        log.info("Enviando email de bienvenida a: {}", event.getEmail());
        emailService.sendWelcomeEmail(event.getEmail(), event.getNombre());
    }

    @Async
    @EventListener
    public void handleScoreCalculado(ScoreCalculadoEvent event) {
        log.info("Score calculado para userId={}: {}", event.getUserId(), event.getNuevoScore());
    }

    @Async
    @EventListener
    public void handleMatchCandidatoEmpresa(MatchCandidatoEmpresaEvent event) {
        log.info("Match encontrado para ofertaId={}, candidatos={}", event.getOfertaId(), event.getCandidatos().size());
    }

    @Async
    @EventListener
    public void handleNotificacionEmail(NotificacionEmailEvent event) {
        log.info("Notificación email para: {} tipo: {}", event.getDestinatario(), event.getTipo());
        emailService.sendEmail(event.getDestinatario(), "Notificación SkillMatch", "Tienes una nueva notificación en SkillMatch Platform.");
    }
}
