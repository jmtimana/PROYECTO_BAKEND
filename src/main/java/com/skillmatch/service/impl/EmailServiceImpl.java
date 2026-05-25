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
        String subject = "Welcome to SkillMatch";
        String html = "<h1>Welcome, " + nombre + "!</h1>"
                + "<p>Thank you for registering at SkillMatch. Complete evaluations and connect your GitHub profile "
                + "to improve your score and find the best job opportunities.</p>";
        sendEmail(to, subject, html);
    }

    @Override
    @Async
    public void sendEvaluacionCompletada(String to, String nombre, String evaluacion, Double score) {
        String subject = "Evaluation Completed - " + evaluacion;
        String html = "<h1>Evaluation completed!</h1>"
                + "<p>Hi " + nombre + ", you have completed the evaluation: <strong>" + evaluacion + "</strong></p>"
                + "<p>Your score: <strong>" + (score != null ? String.format("%.2f", score) : "N/A") + "</strong></p>";
        sendEmail(to, subject, html);
    }

    @Override
    @Async
    public void sendMatchEmpresa(String to, String empresaNombre, String ofertaTitulo, int candidatosCount) {
        String subject = "New candidates for " + ofertaTitulo;
        String html = "<h1>New candidates found</h1>"
                + "<p>Hi " + empresaNombre + ",</p>"
                + "<p><strong>" + candidatosCount + "</strong> matching candidates were found "
                + "for your offer: <strong>" + ofertaTitulo + "</strong></p>"
                + "<p>Review the profiles on SkillMatch and contact the best talents.</p>";
        sendEmail(to, subject, html);
    }

    @Override
    @Async
    public void sendPasswordRecovery(String to, String token) {
        String subject = "Password Recovery";
        String html = "<h1>Reset your password</h1>"
                + "<p>Click the link below to reset your password:</p>"
                + "<p><a href='https://skillmatch.app/reset-password?token=" + token + "'>Reset Password</a></p>"
                + "<p>This link will expire in 1 hour.</p>";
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
            log.info("Email sent to: {} - Subject: {}", to, subject);
        } catch (Exception e) {
            log.error("Error sending email to {}: {}", to, e.getMessage());
            throw new EmailSendingException("Error sending email to " + to, e);
        }
    }
}
