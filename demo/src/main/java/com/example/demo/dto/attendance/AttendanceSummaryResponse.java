package com.example.demo.dto.attendance;

import com.example.demo.model.student.Student;
import java.math.BigDecimal;
import java.util.Map;

public record AttendanceSummaryResponse(
        Integer id, String registerNumber, String name,
        Map<String, BigDecimal> semesterAttendance) {

    public static AttendanceSummaryResponse from(Student s, Map<String, BigDecimal> attendance) {
        return new AttendanceSummaryResponse(
                s.getId(), s.getRegisterNumber(), s.getName(), attendance);
    }
}
