package com.skillmatch.scheduler;

import com.skillmatch.repository.UserRepository;
import com.skillmatch.service.GithubService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class GithubSyncScheduler {

    private final UserRepository userRepository;
    private final GithubService githubService;

    @Scheduled(fixedDelay = 86400000)
    public void syncAllGithubUsers() {
        log.info("Iniciando sincronización de todos los usuarios de GitHub...");
        var users = userRepository.findUsersWithGithubToken();
        users.forEach(user -> {
            try {
                githubService.syncAsync(user.getId());
            } catch (Exception e) {
                log.error("Error syncing GitHub for user {}: {}", user.getId(), e.getMessage());
            }
        });
        log.info("Sincronización de GitHub completada para {} usuarios", users.size());
    }
}
