package com.portfolio.config;

import com.portfolio.entity.AdminUser;
import com.portfolio.repository.AdminUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email}")
    private String defaultEmail;

    @Value("${app.admin.password}")
    private String defaultPassword;

    public DataInitializer(
            AdminUserRepository adminUserRepository,
            PasswordEncoder passwordEncoder) {
        this.adminUserRepository = adminUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        AdminUser admin = adminUserRepository.findByEmail(defaultEmail)
                .orElseGet(() -> AdminUser.builder()
                        .email(defaultEmail)
                        .role("ROLE_ADMIN")
                        .build());

        admin.setEmail(defaultEmail);
        admin.setPassword(passwordEncoder.encode(defaultPassword));
        admin.setRole("ROLE_ADMIN");

        adminUserRepository.save(admin);

        // Temporary diagnostic
        boolean matches = passwordEncoder.matches(
                defaultPassword,
                admin.getPassword()
        );

        log.info("Admin account initialized/updated: {}", defaultEmail);
        log.info("Admin password BCrypt match test: {}", matches);
    }
}
