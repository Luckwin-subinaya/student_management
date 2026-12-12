package com.example.demo.dto.attendance;

import java.math.BigDecimal;
import java.util.List;

public record StudentSemesterAttendanceReport(
        Integer semesterId,
        int semesterNumber,
        String academicYear,
        BigDecimal semesterPercentage,
        List<MonthlyCumulativeAttendance> monthlyCumulative) {

    public record MonthlyCumulativeAttendance(
            String month, BigDecimal cumulativePercentage) {
    }
}
