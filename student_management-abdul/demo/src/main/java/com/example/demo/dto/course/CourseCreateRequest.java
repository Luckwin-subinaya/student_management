package com.example.demo.dto.course;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CourseCreateRequest(
        @NotBlank
        @Size(max = 30)
        String code,

        @NotBlank
        @Size(max = 120)
        String name,

        @Positive
        int totalSeats,

        @NotEmpty
        List<@Valid DepartmentShare> allocations
) {
    public record DepartmentShare(
            @NotNull
            @Positive
            Integer departmentId,

            @Min(1)
            @Max(100)
            int percentage
    ) {
    }
}
