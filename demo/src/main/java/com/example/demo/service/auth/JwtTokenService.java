package com.example.demo.service.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

@Service
public class JwtTokenService {

        private static final String ISSUER = "student-management-api";
        private static final Duration TOKEN_LIFETIME = Duration.ofSeconds(5000);

        private final JwtEncoder jwtEncoder;

        public JwtTokenService(JwtEncoder jwtEncoder) {
                this.jwtEncoder = jwtEncoder;
        }

        public IssuedTokenPair createTokenPair(
                        Authentication authentication,
                        String refreshToken) {
                Instant issuedAt = Instant.now();
                Instant expiresAt = issuedAt.plus(TOKEN_LIFETIME);

                List<String> roles = authentication.getAuthorities()
                                .stream()
                                .map(GrantedAuthority::getAuthority)
                                .toList();

                JwtClaimsSet claims = JwtClaimsSet.builder()
                                .issuer(ISSUER)
                                .issuedAt(issuedAt)
                                .expiresAt(expiresAt)
                                .subject(authentication.getName())
                                .claim("roles", roles)
                                .build();

                JwsHeader jwsHeader = JwsHeader.with(MacAlgorithm.HS256).build();

                String accessToken = jwtEncoder
                                .encode(JwtEncoderParameters.from(jwsHeader, claims))
                                .getTokenValue();

                return new IssuedTokenPair(
                                accessToken,
                                refreshToken,
                                "Bearer",
                                TOKEN_LIFETIME.toSeconds());
        }
}
