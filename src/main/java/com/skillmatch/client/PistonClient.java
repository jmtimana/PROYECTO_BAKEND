package com.skillmatch.client;

import com.skillmatch.exception.CodeExecutionException;
import com.skillmatch.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class PistonClient {

    private final WebClient pistonWebClient;

    @Value("${app.piston.run-timeout-ms:10000}")
    private long runTimeoutMs;

    public CompletableFuture<Map> executeCode(String language, String version, String code, String stdin) {
        Map<String, Object> request = Map.of(
                "language", language,
                "version", version,
                "files", List.of(Map.of("content", code)),
                "stdin", stdin != null ? stdin : "",
                "run_timeout", runTimeoutMs
        );

        return pistonWebClient.post()
                .uri("/execute")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofMillis(runTimeoutMs + 2000))
                .doOnError(e -> log.error("Error executing code in Piston: {}", e.getMessage()))
                .onErrorMap(e -> new CodeExecutionException("Error ejecutando código en Piston: " + e.getMessage()))
                .toFuture();
    }
}
