package com.example.demo.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.demo.model.auth.AppUser;
import com.example.demo.repository.auth.AppUserRepository;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

class SuperAdminInitializerTest {

    private AppUserRepository appUserRepository;
    private PasswordEncoder passwordEncoder;
    private SuperAdminInitializer initializer;

    @BeforeEach
    void setUp() {
        appUserRepository = mock(AppUserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        initializer = new SuperAdminInitializer(
                appUserRepository,
                passwordEncoder,
                " root-admin ",
                "test-bootstrap-password"
        );
    }

    @Test
    void createsSuperAdminWithEncodedPasswordWhenNoneExists() {
        when(appUserRepository.findAllByRole("SUPERADMIN")).thenReturn(List.of());
        when(appUserRepository.findByUsername("root-admin"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("test-bootstrap-password"))
                .thenReturn("encoded-password");

        initializer.run(mock(ApplicationArguments.class));

        ArgumentCaptor<AppUser> userCaptor = ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(userCaptor.capture());
        assertEquals("SUPERADMIN", userCaptor.getValue().getRole());
        assertEquals("encoded-password", userCaptor.getValue().getPasswordHash());
        verify(passwordEncoder).encode("test-bootstrap-password");
    }

    @Test
    void doesNotCreateAnotherSuperAdminWhenConfiguredAccountAlreadyExists() {
        AppUser superAdmin = new AppUser("root-admin", "existing-hash");
        superAdmin.setRole("SUPERADMIN");
        when(appUserRepository.findAllByRole("SUPERADMIN"))
                .thenReturn(List.of(superAdmin));
        when(appUserRepository.findByUsername("root-admin"))
                .thenReturn(Optional.of(superAdmin));

        initializer.run(mock(ApplicationArguments.class));

        verify(appUserRepository, org.mockito.Mockito.never()).save(any(AppUser.class));
    }
}
