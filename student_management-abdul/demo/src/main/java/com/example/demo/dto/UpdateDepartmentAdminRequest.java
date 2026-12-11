package com.example.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateDepartmentAdminRequest(
        @NotNull(message = "Department ID is required")
        @Positive(message = "Department ID must be positive")
        Integer departmentId,

        @Size(min = 12, max = 64, message = "Password must be 12 to 64 characters")
        String newPassword
) {
}
