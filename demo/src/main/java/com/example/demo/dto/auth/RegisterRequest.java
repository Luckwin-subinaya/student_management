package com.example.demo.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Username is required")
        @Size(min = 3, max = 80, message = "Username must be 3 to 80 characters")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 12, max = 64, message = "Password must be 12 to 64 characters")
        String password
) {
}
