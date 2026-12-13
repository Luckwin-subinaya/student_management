package com.example.demo.dto.student;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record StudentCreateRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        String name,

        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        Integer departmentId,

        @NotNull(message = "CGPA is required")
        @DecimalMin(value = "0.0", inclusive = true, message = "CGPA cannot be negative")
        Double cgpa,

        @NotNull(message = "Email is required")
        @Size(min = 2, max = 100, message = "Email is not in the correct length")
        @Email(message = "Email format is invalid")
        String email,

        @NotBlank(message = "Register number is required")
        @Pattern(
                regexp = "\\d{2}[A-Za-z]{2,6}\\d{2}",
                message = "Use YYDEPTNN format, e.g. 26CS01")
        String registerNumber,

        @NotBlank(message = "Password is required")
        @Size(min = 12, max = 64, message = "Password must be 12 to 64 characters")
        @Pattern(
                regexp = "(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s]).{12,64}",
                message = "Password must be 12 to 64 characters and include an uppercase letter, a number, and a special symbol")
        String password
) {
}
