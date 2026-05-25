package com.skillmatch.service.impl;

import com.skillmatch.exception.EmailSendingException;
import com.skillmatch.service.EmailService;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.resend.from-email:noreply@skillmatch.com}")
    private String fromEmail;

    @Override
    @Async
    public void sendWelcomeEmail(String to, String nombre) {
        String subject = "Bienvenido a SkillMatch";
        String html = "<h1>¡Bienvenido, " + nombre + "!</h1>"
                + "<p>Gracias por registrarte en SkillMatch. Completa evaluaciones y conecta tu perfil de GitHub "
                + "para mejorar tu score y encontrar las mejores oportunidades laborales.</p>";
        sendEmail(to, subject, html);
    }

    @Override
    @Async
    public void sendEvaluacionCompletada(String to, String nombre, String evaluacion, Double score) {
        String subject = "Evaluación Completada - " + evaluacion;
        String html = "<h1>¡Evaluación completada!</h1>"
                + "<p>Hola " + nombre + ", has completado la evaluación: <strong>" + evaluacion + "</strong></p>"
                + "<p>Tu puntuación: <strong>" + (score != null ? String.format("%.2f", score) : "N/A") + "</strong></p>";
        sendEmail(to, subject, html);
    }

    @Override
    @Async
    public void sendMatchEmpresa(String to, String empresaNombre, String ofertaTitulo, int candidatosCount) {
        String subject = "Nuevos candidatos para " + ofertaTitulo;
        String html = "<h1>Nuevos candidatos encontrados</h1>"
                + "<p>Hola " + empresaNombre + ",</p>"
                + "<p>Se encontraron <strong>" + candidatosCount + "</strong> candidatos compatibles "
                + "para tu oferta: <strong>" + ofertaTitulo + "</strong></p>"
                + "<p>Revisa los perfiles en SkillMatch y contacta a los mejores talentos.</p>";
        sendEmail(to, subject, html);
    }

    @Override
    @Async
    public void sendPasswordRecovery(String to, String token) {
        String subject = "Recuperación de Contraseña";
        String html = "<h1>Recupera tu contraseña</h1>"
                + "<p>Haz clic en el siguiente enlace para restablecer tu contraseña:</p>"
                + "<p><a href='https://skillmatch.app/reset-password?token=" + token + "'>Restablecer Contraseña</a></p>"
                + "<p>Este enlace expirará en 1 hora.</p>";
        sendEmail(to, subject, html);
    }

    @Override
    public void sendEmail(String to, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(message);
            log.info("Email enviado a: {} - Asunto: {}", to, subject);
        } catch (Exception e) {
            log.error("Error enviando email a {}: {}", to, e.getMessage());
            throw new EmailSendingException("Error al enviar email a " + to, e);
        }
    }
}
