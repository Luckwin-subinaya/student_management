package com.example.demo.service;

public record IssuedTokenPair(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresIn
) {
}
