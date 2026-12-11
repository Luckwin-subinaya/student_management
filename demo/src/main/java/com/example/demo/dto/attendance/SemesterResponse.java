package com.example.demo.dto.attendance;

import com.example.demo.model.attendance.Semester;
import java.time.LocalDateTime;
import java.util.List;

public record SemesterResponse(
        Integer id, int semesterNumber, Integer departmentId, String department,
        String academicYear, int requiredMonths, int uploadedCount,
        List<String> uploadedMonths, String status,
        LocalDateTime createdAt, LocalDateTime completedAt) {

    public static SemesterResponse from(Semester s) {
        return new SemesterResponse(s.getId(), s.getSemesterNumber(),
                s.getDepartment().getId(), s.getDepartment().getDepartment(),
                s.getAcademicYear(), s.getRequiredMonths(), s.months().size(),
                s.months(), s.getStatus().name(), s.getCreatedAt(), s.getCompletedAt());
    }
}
