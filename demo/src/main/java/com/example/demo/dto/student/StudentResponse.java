package com.example.demo.dto.student;

import java.math.BigDecimal;
import java.util.Map;
public record StudentResponse(
        Integer id,
        String name,
        Integer departmentId,
        String department,
        Double cgpa,
        String email,
        String registerNumber,
        Map<String, BigDecimal> semesterAttendance) {

}
