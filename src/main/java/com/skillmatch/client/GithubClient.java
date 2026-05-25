package com.skillmatch.client;

import com.skillmatch.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubClient {

    private final WebClient githubWebClient;

    public Map<String, Object> getUserProfile(String token) {
        try {
            return githubWebClient.get()
                    .uri("/user")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Error fetching GitHub profile: {}", e.getMessage());
            throw new ExternalServiceException("Error al obtener perfil de GitHub: " + e.getMessage());
        }
    }

    public List<Map<String, Object>> getUserRepos(String token) {
        try {
            return githubWebClient.get()
                    .uri("/user/repos?per_page=100&sort=updated&type=all")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();
        } catch (Exception e) {
            log.error("Error fetching GitHub repos: {}", e.getMessage());
            throw new ExternalServiceException("Error al obtener repositorios de GitHub: " + e.getMessage());
        }
    }

    public Map<String, Object> getRepoLanguages(String token, String owner, String repo) {
        try {
            return githubWebClient.get()
                    .uri("/repos/" + owner + "/" + repo + "/languages")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.warn("Error fetching languages for {}/{}: {}", owner, repo, e.getMessage());
            return Map.of();
        }
    }
}
