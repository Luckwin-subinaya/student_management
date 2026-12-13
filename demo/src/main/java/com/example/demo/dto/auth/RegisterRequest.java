package com.example.demo.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Email format is invalid")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,

        @NotBlank(message = "Password is required")
        @Size(min = 12, max = 64, message = "Password must be 12 to 64 characters")
        @Pattern(
                regexp = "(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{12,64}",
                message = "Password must include an uppercase letter, a number, and a special symbol")
        String password
) {
}
