package com.example.demo.dto.course;

public record AdminDepartmentCourseResponse(
        Integer departmentId,
        String departmentName,
        Long courseId,
        String courseCode,
        String courseName,
        int totalSeats,
        int allocationPercent,
        int departmentSeatLimit,
        long departmentEnrolled,
        boolean active
) {
}
