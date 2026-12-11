package com.example.demo.dto.enrollment;

import java.time.Instant;

public record EnrollmentResponse(
        Long enrollmentId,
        Long courseId,
        String courseCode,
        String courseName,
        Integer studentId,
        String departmentName,
        int departmentSeatLimit,
        long departmentEnrolled,
        long availableSeats,
        Instant enrolledAt
) {
}
