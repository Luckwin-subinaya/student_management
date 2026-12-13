package com.example.demo.dto.course;

public record CourseAvailabilityResponse(
        Long courseId,
        String code,
        String name,
        int totalSeats,
        int departmentAllocationPercent,
        int departmentSeatLimit,
        long departmentEnrolled,
        long availableSeats,
        boolean enrolled
) {
}
