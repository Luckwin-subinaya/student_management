package com.example.demo.model.student;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.example.demo.model.attendance.Semester;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StudentAttendanceTest {

    @Test
    void exposesOnlyAddedSemestersAndAveragesMonthlyPercentages() {
        Student student = new Student();
        Semester semester = new Semester(2, null, "2026-2027", 3);

        assertEquals(Map.of(), student.getSemesterAttendance());

        student.initializeSemesterAttendance(semester);
        assertEquals(1, ((Map) student.getSemesterAttendance()).size());
        assertNull(((Map) student.getSemesterAttendance()).get("Semester 2 (2026-2027)"));

        student.recordMonthlyAttendance(semester, new BigDecimal("50"), 0);
        student.recordMonthlyAttendance(semester, new BigDecimal("100"), 1);

        assertEquals(
                new BigDecimal("75.00000000"),
                ((Map) student.getSemesterAttendance()).get("Semester 2 (2026-2027)"));
        assertEquals(1, ((Map) student.getSemesterAttendance()).size());
    }
}
