package com.mugila.ai_resume_screening_system.config;

import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the FIRST admin account at startup.
 *
 * There is intentionally NO public endpoint that creates admins.
 * The admin is created only when the person who runs the server sets
 * these environment variables (or the matching app.admin.* properties):
 *
 *     ADMIN_EMAIL      e.g. admin@example.com
 *     ADMIN_PASSWORD   at least 8 characters
 *     ADMIN_NAME       optional, defaults to "Administrator"
 *
 * It does nothing when the variables are missing or when an account
 * with that email already exists. The password is never logged.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log =
            LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${app.admin.name:Administrator}")
    private String adminName;

    public AdminBootstrap(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {

            log.info("ADMIN_EMAIL / ADMIN_PASSWORD not set - "
                    + "no admin account will be created.");
            return;
        }

        String email = adminEmail.trim().toLowerCase();

        if (adminPassword.length() < 8) {
            log.error("ADMIN_PASSWORD must be at least 8 characters. "
                    + "Admin account was NOT created.");
            return;
        }

        User existing = userRepository.findByEmail(email);

        if (existing != null) {

            if ("ADMIN".equalsIgnoreCase(existing.getRole())) {
                log.info("Admin account {} already exists.", email);
            } else {
                log.warn("An account with email {} already exists with role {}. "
                                + "Use a different ADMIN_EMAIL.",
                        email, existing.getRole());
            }

            return;
        }

        User admin = new User();
        admin.setName(adminName == null || adminName.isBlank()
                ? "Administrator" : adminName.trim());
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole("ADMIN");

        userRepository.save(admin);

        log.info("Initial admin account created for {}.", email);
    }
}
