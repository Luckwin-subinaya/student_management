package com.example.demo.service.auth;

import com.example.demo.exception.InvalidCredentialsException;
import com.example.demo.exception.PasswordTooLongException;
import com.example.demo.exception.UsernameAlreadyExistsException;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.auth.RefreshToken;
import com.example.demo.repository.auth.AppUserRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            RefreshTokenService refreshTokenService) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public void register(String username, String rawPassword) {
        String normalizedUsername =
                username.trim().toLowerCase(Locale.ROOT);

        if (appUserRepository.existsByUsername(normalizedUsername)) {
            throw new UsernameAlreadyExistsException(
                    "Username is already taken");
        }

        ensureBcryptPasswordLength(rawPassword);

        String encodedPassword = passwordEncoder.encode(rawPassword);
        AppUser appUser =
                new AppUser(normalizedUsername, encodedPassword);

        if (!"USER".equals(appUser.getRole())) {
            throw new IllegalStateException(
                    "Public registration can only create regular user accounts");
        }

        appUserRepository.save(appUser);
    }


    
    @Transactional
    public IssuedTokenPair login(String username, String rawPassword) {
        String normalizedUsername =
                username.trim().toLowerCase(Locale.ROOT);

        ensureBcryptPasswordLength(rawPassword);

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    normalizedUsername,
                                    rawPassword
                            )
                    );

            AppUser appUser = appUserRepository
                    .findByUsername(normalizedUsername)
                    .orElseThrow(() ->
                            new InvalidCredentialsException(
                                    "Invalid username or password"));

            String refreshToken =
                    refreshTokenService.create(appUser);

            return jwtTokenService.createTokenPair(
                    authentication,
                    refreshToken
            );
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException(
                    "Invalid username or password");
        }
    }

    @Transactional
    public IssuedTokenPair refresh(String rawRefreshToken) {
        RefreshToken oldRefreshToken =
                refreshTokenService.validateAndRotate(rawRefreshToken);

        AppUser appUser = oldRefreshToken.getAppUser();

        //request details (sub,role) they are encoded as token 
        //while return this token is returned as authentication obj
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        appUser.getUsername(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + appUser.getRole()))
                );

        String newRefreshToken =
                refreshTokenService.create(appUser);

        return jwtTokenService.createTokenPair(
                authentication,
                newRefreshToken
        );
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private void ensureBcryptPasswordLength(String rawPassword) {
        int passwordByteLength =
                rawPassword.getBytes(StandardCharsets.UTF_8).length;

        if (passwordByteLength > 72) {
            throw new PasswordTooLongException(
                    "Password must not exceed 72 UTF-8 bytes");
        }
    }
}
