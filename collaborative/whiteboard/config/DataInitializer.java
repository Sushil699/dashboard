package com.collaborative.whiteboard.config;

import com.collaborative.whiteboard.domain.entity.User;
import com.collaborative.whiteboard.domain.entity.enums.UserRole;
import com.collaborative.whiteboard.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner bootstrapAdmin(
            @Value("${app.bootstrap-admin-email:}") String adminEmail,
            @Value("${app.bootstrap-admin-password:}") String adminPassword,
            @Value("${app.bootstrap-admin-username:admin}") String adminUsername
    ) {
        return args -> {
            if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
                return;
            }
            if (userRepository.existsByEmail(adminEmail.trim().toLowerCase())) {
                return;
            }
            User admin = User.builder()
                    .email(adminEmail.trim().toLowerCase())
                    .username(adminUsername)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .role(UserRole.ADMIN)
                    .build();
            userRepository.save(admin);
            log.warn("Bootstrapped ADMIN user {} — disable app.bootstrap-admin-* in production", adminEmail);
        };
    }
}
