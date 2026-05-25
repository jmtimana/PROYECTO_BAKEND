package com.skillmatch.client;

import com.skillmatch.exception.EmailSendingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class ResendClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${app.resend.api-key}")
    private String apiKey;

    public void sendEmail(String from, String to, String subject, String htmlContent) {
        try {
            WebClient client = webClientBuilder
                    .baseUrl("https://api.resend.com")
                    .defaultHeader("Authorization", "Bearer " + apiKey)
                    .build();

            Map<String, Object> request = Map.of(
                    "from", from,
                    "to", to,
                    "subject", subject,
                    "html", htmlContent
            );

            client.post()
                    .uri("/email")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error sending email via Resend: {}", e.getMessage());
            throw new EmailSendingException("Error al enviar email: " + e.getMessage());
        }
    }
}
