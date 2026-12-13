package com.example.demo.dto.department;

import org.jspecify.annotations.Nullable;

public record DepartmentAdminResponse(
        Long id,
        String email,
        Integer departmentId,
        String departmentName
) {

    
}
