package com.example.demo.dto.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentAccountRequest(
        @NotBlank
        @Size(min = 3, max = 80)
        String username,

        @Size(min = 12, max = 64)
        String password
) {
}
