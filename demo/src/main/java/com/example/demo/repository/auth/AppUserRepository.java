package com.example.demo.repository.auth;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.auth.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByStudent_Id(Integer studentId);

    Optional<AppUser> findByStudent_Id(Integer studentId);

    List<AppUser> findAllByRole(String role);
}
