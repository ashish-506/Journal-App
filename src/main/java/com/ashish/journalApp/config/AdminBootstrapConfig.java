package com.ashish.journalApp.config;

import com.ashish.journalApp.entity.User;
import com.ashish.journalApp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AdminBootstrapConfig implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin.username:}")
    private String adminUsername;

    @Value("${app.bootstrap.admin.password:}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (adminUsername == null || adminUsername.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            log.info("Admin bootstrap skipped: credentials not configured");
            return;
        }

        String normalizedUsername = adminUsername.trim().toLowerCase();
        if (userRepository.existsByUserName(normalizedUsername)) {
            log.debug("Bootstrap admin '{}' already exists", normalizedUsername);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        User admin = User.builder()
                .userName(normalizedUsername)
                .password(passwordEncoder.encode(adminPassword))
                .roles(List.of("USER", "ADMIN"))
                .sentimentAnalysis(false)
                .createdAt(now)
                .updatedAt(now)
                .build();

        userRepository.save(admin);
        log.info("Bootstrap admin '{}' created successfully", normalizedUsername);
    }
}