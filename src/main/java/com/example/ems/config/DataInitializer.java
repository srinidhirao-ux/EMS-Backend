package com.example.ems.config;

import com.example.ems.model.Admin;
import com.example.ems.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Set;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner seedAdmin(AdminRepository adminRepository,
                                PasswordEncoder passwordEncoder,
                                AdminBootstrapProperties adminProperties) {
        return args -> adminRepository.findByUsername(adminProperties.username())
                .ifPresentOrElse(existingAdmin -> {
                    existingAdmin.setPassword(passwordEncoder.encode(adminProperties.password()));
                    existingAdmin.setUpdatedAt(Instant.now());
                    adminRepository.save(existingAdmin);
                    log.info("Admin account synchronized for username={}", existingAdmin.getUsername());
                }, () -> {
                    Admin admin = Admin.builder()
                            .username(adminProperties.username())
                            .password(passwordEncoder.encode(adminProperties.password()))
                            .roles(Set.of("ROLE_ADMIN"))
                            .createdAt(Instant.now())
                            .updatedAt(Instant.now())
                            .build();
                    adminRepository.save(admin);
                    log.info("Admin account created for username={}", admin.getUsername());
                });
    }
}
