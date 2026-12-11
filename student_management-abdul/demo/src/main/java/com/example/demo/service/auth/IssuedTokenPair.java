package com.example.demo.service.auth;

public record IssuedTokenPair(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresIn
) {
}
