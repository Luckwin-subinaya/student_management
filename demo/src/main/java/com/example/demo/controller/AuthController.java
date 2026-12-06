package com.example.demo.controller;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.TokenResponse;
import com.example.demo.exception.InvalidRefreshTokenException;
import com.example.demo.service.AuthService;
import com.example.demo.service.IssuedTokenPair;
import java.time.Duration;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private static final String REFRESH_COOKIE_NAME = "refresh_token";

    private final AuthService authService;
    private final long refreshTokenExpirationDays;
    private final boolean refreshCookieSecure;

    public AuthController(
            AuthService authService,
            @Value("${app.refresh-token.expiration-days:7}")
            long refreshTokenExpirationDays,
            @Value("${app.refresh-token.cookie-secure:false}")
            boolean refreshCookieSecure) {
        this.authService = authService;
        this.refreshTokenExpirationDays = refreshTokenExpirationDays;
        this.refreshCookieSecure = refreshCookieSecure;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid @RequestBody RegisterRequest request) {
        authService.register(request.username(), request.password());
        return ResponseEntity.status(201).build();
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @Valid @RequestBody LoginRequest request) {
        IssuedTokenPair tokens =
                authService.login(request.username(), request.password());

        return tokenResponseWithRefreshCookie(tokens);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @CookieValue(
                    name = REFRESH_COOKIE_NAME,
                    required = false)
            String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new InvalidRefreshTokenException("Invalid refresh token");
        }

        IssuedTokenPair tokens = authService.refresh(refreshToken);
        return tokenResponseWithRefreshCookie(tokens);
    }

    private ResponseEntity<TokenResponse> tokenResponseWithRefreshCookie(
            IssuedTokenPair tokens) {
        ResponseCookie refreshCookie = ResponseCookie
                .from(REFRESH_COOKIE_NAME, tokens.refreshToken())
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .sameSite("Strict")
                .path("/auth/refresh")
                .maxAge(Duration.ofDays(refreshTokenExpirationDays))
                .build();

        TokenResponse response = new TokenResponse(
                tokens.accessToken(),
                tokens.tokenType(),
                tokens.accessTokenExpiresIn()
        );

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie.toString())
                .body(response);
    }
}
