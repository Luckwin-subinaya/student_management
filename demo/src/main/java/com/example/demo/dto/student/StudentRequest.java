package com.example.demo.dto.student;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
//import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        String name,


        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        Integer departmentId,

        @NotNull(message="cgpa is required")
        @DecimalMin(value="0.0", inclusive=true, message="cgpa cannot be negative")
        Double cgpa,

        @NotNull (message="Email is required")
        @Size(min=2,max=100, message="email is not in correct length")
        @Email(message="Email format is invalid")
        String email,

        @NotBlank(message = "Register number is required")
        @jakarta.validation.constraints.Pattern(regexp = "[A-Za-z0-9-]{1,30}",
                message = "Use letters, digits or hyphen (max 30)")
        String registerNumber
) {
}
