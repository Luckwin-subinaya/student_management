package com.example.demo.dto.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record RegisterNumberRequest(
        @NotBlank(message = "Register number is required")
        @Pattern(regexp = "[A-Za-z0-9-]{1,30}", message = "Use letters, digits or hyphen (max 30)")
        String registerNumber) {
}