package com.skillmatch.config;

import com.skillmatch.model.entity.Role;
import com.skillmatch.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        if (roleRepository.count() > 0) {
            log.info("Roles already exist in DB, skipping initialization");
            return;
        }

        log.info("Initializing roles...");

        roleRepository.save(Role.builder().nombre("ROLE_USER").build());
        roleRepository.save(Role.builder().nombre("ROLE_EMPRESA").build());
        roleRepository.save(Role.builder().nombre("ROLE_ADMIN").build());

        log.info("Roles created successfully: ROLE_USER, ROLE_EMPRESA, ROLE_ADMIN");
    }
}
