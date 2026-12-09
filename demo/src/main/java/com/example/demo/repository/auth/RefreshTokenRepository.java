package com.example.demo.repository.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.auth.RefreshToken;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void deleteAllByAppUser_Id(Long userId);

}
