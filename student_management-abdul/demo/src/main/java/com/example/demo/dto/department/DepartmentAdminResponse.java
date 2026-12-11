package com.example.demo.dto.department;

public record DepartmentAdminResponse(
        Long id,
        String username,
        Integer departmentId,
        String departmentName
) {
}
