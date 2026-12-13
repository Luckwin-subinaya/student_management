package com.example.demo.config;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.util.Base64;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import static org.springframework.security.authorization.AuthorityReactiveAuthorizationManager.hasAnyRole;

@Configuration
public class SecurityConfig {
    @Bean

    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                HttpMethod.POST,
                                "/auth/register",
                                "/auth/login",
                                "/auth/refresh"
                        ).permitAll()
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()
                        .requestMatchers("/admin/department-admins/**")
                        .hasRole("SUPERADMIN")
                        .requestMatchers("/admin/departments/**")
                        .hasRole("SUPERADMIN")
                        .requestMatchers(HttpMethod.GET, "/students/me")
                        .hasRole("USER")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/students",
                                "/students/**"
                        ).hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/students",
                                "/students/**"
                        ).hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/students",
                                "/students/**"
                        ).hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/students",
                                "/students/**"
                        ).hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/students",
                                "/students/**"
                        ).hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers("/students/**").denyAll()
                        .requestMatchers(HttpMethod.POST, "/auth/logout").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/department/me")
                        .hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/announcements")
                        .hasAnyRole("USER", "DEPARTMENT_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/announcements")
                        .hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers("/api/semesters", "/api/semesters/**")
                        .hasRole("DEPARTMENT_ADMIN")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/attendance/me",
                                "/api/attendance/me/**"
                        )
                        .hasRole("USER")
                        .requestMatchers(HttpMethod.GET, "/api/attendance/**")
                        .hasAnyRole("USER", "DEPARTMENT_ADMIN")
                        .requestMatchers(
                                HttpMethod.GET,
                               "/courses",
                                "/courses/**"
                        ).hasRole("USER")
                        .requestMatchers(
                                HttpMethod.POST,
                                "/courses/*/enroll"
                        ).hasRole("USER")
                        .requestMatchers("/admin/**")
                        .hasAnyRole("SUPERADMIN")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String encodedSecret) {
        final byte[] keyBytes;

        try {
            keyBytes = Base64.getDecoder().decode(encodedSecret);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException(
                    "app.jwt.secret must contain a valid Base64 value",
                    exception
            );
        }

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "app.jwt.secret must decode to at least 32 bytes"
            );
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer("student-management-api")
        );

        return decoder;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthorityPrefix("");
        grantedAuthoritiesConverter.setAuthoritiesClaimName("roles");

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);

        return jwtAuthenticationConverter;
    }
}