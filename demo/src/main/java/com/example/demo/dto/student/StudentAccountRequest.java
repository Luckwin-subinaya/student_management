package com.example.demo.dto.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record StudentAccountRequest(
        @NotBlank
        @Size(min = 3, max = 80)
        String username,

        @Size(min = 12, max = 64)
        @Pattern(
                regexp = "(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{12,64}",
                message = "Password must include an uppercase letter, a number, and a special symbol")
        String password
) {
}
