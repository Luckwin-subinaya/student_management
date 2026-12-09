package com.example.demo.config;

import com.example.demo.model.auth.AppUser;
import com.example.demo.repository.auth.AppUserRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SuperAdminInitializer implements ApplicationRunner {

    private static final String SUPERADMIN_ROLE = "SUPERADMIN";

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String rawPassword;

    public SuperAdminInitializer(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.superadmin.username}") String username,
            @Value("${app.superadmin.password}") String rawPassword) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.rawPassword = rawPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
        if (normalizedUsername.isBlank()) {
            throw new IllegalStateException(
                    "SUPERADMIN_USERNAME must not be blank");
        }

        if (rawPassword == null || rawPassword.isBlank()
                || rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                    "SUPERADMIN_PASSWORD must be non-blank and at most 72 UTF-8 bytes");
        }

        List<AppUser> existingSuperAdmins =
                appUserRepository.findAllByRole(SUPERADMIN_ROLE);
        AppUser configuredAccount = appUserRepository
                .findByUsername(normalizedUsername)
                .orElse(null);

        if (configuredAccount != null) {
            if (!SUPERADMIN_ROLE.equals(configuredAccount.getRole())
                    || configuredAccount.getDepartment() != null
                    || existingSuperAdmins.size() != 1
                    || !existingSuperAdmins.get(0).getUsername()
                            .equals(normalizedUsername)) {
                throw new IllegalStateException(
                        "Configured superadmin username conflicts with an existing account");
            }
            return;
        }

        if (!existingSuperAdmins.isEmpty()) {
            throw new IllegalStateException(
                    "A different superadmin account already exists");
        }

        AppUser superAdmin = new AppUser(
                normalizedUsername,
                passwordEncoder.encode(rawPassword)
        );
        superAdmin.setRole(SUPERADMIN_ROLE);
        appUserRepository.save(superAdmin);
    }
}
