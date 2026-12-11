package com.example.demo.dto.student;

public record StudentResponse(
        Integer id,
        String name,
        Integer departmentId,
        String department,
        Double cgpa,
        String email,
        String registerNumber) {
}
