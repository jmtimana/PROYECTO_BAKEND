package com.skillmatch.service.impl;

import com.skillmatch.dto.request.GithubConnectRequest;
import com.skillmatch.dto.response.GithubProfileResponse;
import com.skillmatch.dto.response.GithubRepoResponse;
import com.skillmatch.exception.ExternalServiceException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.model.entity.User;
import com.skillmatch.repository.UserRepository;
import com.skillmatch.service.GithubService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import org.springframework.core.ParameterizedTypeReference;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class GithubServiceImpl implements GithubService {

    private final UserRepository userRepository;
    private final WebClient githubWebClient;

    @Override
    public GithubProfileResponse connect(GithubConnectRequest request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        try {
            Map<String, Object> response = githubWebClient.get()
                    .uri("/user")
                    .header("Authorization", "Bearer " + request.getGithubToken())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response == null) {
                throw new ExternalServiceException("No se pudo obtener perfil de GitHub");
            }

            String githubUsername = (String) response.get("login");
            user.setGithubUsername(githubUsername);
            user.setGithubToken(request.getGithubToken());
            user.setGithubConnectedAt(LocalDateTime.now());
            userRepository.save(user);

            log.info("GitHub conectado para usuario: {} con username: {}", userId, githubUsername);

            return fetchGithubProfile(response);

        } catch (Exception e) {
            log.error("Error conectando GitHub para usuario {}: {}", userId, e.getMessage());
            throw new ExternalServiceException("Error al conectar con GitHub: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public GithubProfileResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getGithubUsername() == null) {
            throw new ExternalServiceException("El usuario no tiene GitHub conectado");
        }

        try {
            Map<String, Object> response = githubWebClient.get()
                    .uri("/users/" + user.getGithubUsername())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response == null) {
                throw new ExternalServiceException("No se pudo obtener perfil de GitHub");
            }

            return fetchGithubProfile(response);

        } catch (Exception e) {
            log.error("Error obteniendo perfil GitHub para usuario {}: {}", userId, e.getMessage());
            throw new ExternalServiceException("Error al obtener perfil de GitHub: " + e.getMessage());
        }
    }

    @Override
    @Async
    public void syncAsync(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getGithubUsername() == null || user.getGithubToken() == null) {
            log.warn("Usuario {} no tiene GitHub configurado para sync", userId);
            return;
        }

        try {
            Map<String, Object> response = githubWebClient.get()
                    .uri("/users/" + user.getGithubUsername())
                    .header("Authorization", "Bearer " + user.getGithubToken())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response != null) {
                Double score = calcularScoreDesdeResponse(response);
                user.setGithubScore(score);
                userRepository.save(user);
                log.info("GitHub sync completado para usuario {} con score: {}", userId, score);
            }
        } catch (Exception e) {
            log.error("Error en sync GitHub para usuario {}: {}", userId, e.getMessage());
        }
    }

    @Override
    public Double calcularGithubScore(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (user.getGithubUsername() == null) {
            return 0.0;
        }

        try {
            Map<String, Object> response = githubWebClient.get()
                    .uri("/users/" + user.getGithubUsername())
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                    .block();

            if (response == null) return 0.0;

            Double score = calcularScoreDesdeResponse(response);
            user.setGithubScore(score);
            userRepository.save(user);
            return score;

        } catch (Exception e) {
            log.error("Error calculando GitHub score para usuario {}: {}", userId, e.getMessage());
            return user.getGithubScore() != null ? user.getGithubScore() : 0.0;
        }
    }

    private GithubProfileResponse fetchGithubProfile(Map<String, Object> response) {
        String reposUrlRaw = (String) response.get("repos_url");
        if (reposUrlRaw == null) {
            log.warn("repos_url no encontrado en respuesta de GitHub");
            return GithubProfileResponse.builder()
                    .githubUsername((String) response.get("login"))
                    .repos(List.of())
                    .build();
        }
        String reposUrl = reposUrlRaw.replace("https://api.github.com", "");

        List<Map<String, Object>> reposData;
        try {
            reposData = githubWebClient.get()
                    .uri(reposUrl + "?sort=updated&per_page=10")
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<Map<String, Object>>>() {})
                    .block();
        } catch (Exception e) {
            reposData = List.of();
        }

        List<GithubRepoResponse> repos = reposData != null
                ? reposData.stream().map(r -> GithubRepoResponse.builder()
                        .name((String) r.get("name"))
                        .description((String) r.get("description"))
                        .language((String) r.get("language"))
                        .stars(r.get("stargazers_count") != null
                                ? ((Number) r.get("stargazers_count")).intValue() : 0)
                        .forks(r.get("forks_count") != null
                                ? ((Number) r.get("forks_count")).intValue() : 0)
                        .build()).collect(Collectors.toList())
                : List.of();

        Double score = calcularScoreDesdeResponse(response);

        return GithubProfileResponse.builder()
                .githubUsername((String) response.get("login"))
                .avatarUrl((String) response.get("avatar_url"))
                .bio((String) response.get("bio"))
                .publicRepos(response.get("public_repos") != null
                        ? ((Number) response.get("public_repos")).intValue() : 0)
                .followers(response.get("followers") != null
                        ? ((Number) response.get("followers")).intValue() : 0)
                .following(response.get("following") != null
                        ? ((Number) response.get("following")).intValue() : 0)
                .githubScore(score)
                .repos(repos)
                .build();
    }

    private Double calcularScoreDesdeResponse(Map<String, Object> response) {
        int publicRepos = response.get("public_repos") != null
                ? ((Number) response.get("public_repos")).intValue() : 0;
        int followers = response.get("followers") != null
                ? ((Number) response.get("followers")).intValue() : 0;
        int following = response.get("following") != null
                ? ((Number) response.get("following")).intValue() : 0;

        double score = 0.0;
        score += Math.min(publicRepos / 20.0, 0.3);
        score += Math.min(followers / 50.0, 0.4);
        score += Math.min(following / 30.0, 0.3);

        return Math.min(score, 1.0);
    }
}
