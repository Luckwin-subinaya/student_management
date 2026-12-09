package com.example.demo.dto.auth;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long accessTokenExpiresIn
) {
}
