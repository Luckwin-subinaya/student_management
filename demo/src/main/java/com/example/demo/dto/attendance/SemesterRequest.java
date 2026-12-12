package com.example.demo.dto.attendance;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record SemesterRequest(
        @NotNull @Min(1) @Max(8) Integer semesterNumber,
        @NotNull Integer departmentId,
        @NotNull @Pattern(regexp = "\\d{4}-\\d{4}", message = "Use the form 2026-2027")
        String academicYear,
        @NotNull @Min(1) @Max(12) Integer requiredMonths) {
}
