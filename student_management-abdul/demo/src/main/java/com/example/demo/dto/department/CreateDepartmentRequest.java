package com.example.demo.dto.department;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateDepartmentRequest(
        @NotBlank(message = "Department name is required")
        @Size(min = 2, max = 80, message = "Department name must be 2 to 80 characters")
        String name
) {
}
