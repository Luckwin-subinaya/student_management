package com.example.demo.controller;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.controller.attendance.AttendanceController;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.model.student.Student;
import com.example.demo.repository.attendance.AttendanceColumns;
import com.example.demo.repository.attendance.SemesterRepository;
import com.example.demo.repository.attendance.StudentMonthlyAttendanceRepository;
import com.example.demo.repository.student.StudentRepository;
import com.example.demo.service.attendance.SemesterService;
import com.example.demo.service.student.StudentService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = AttendanceController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class AttendanceControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @MockitoBean
    private SemesterService semesterService;

    @MockitoBean
    private StudentRepository students;

    @MockitoBean
    private AttendanceColumns columns;

    @MockitoBean
    private SemesterRepository semesters;

    @MockitoBean
    private StudentMonthlyAttendanceRepository monthlyAttendance;

    @Test
    void getMyAttendanceReturnsOnlyAuthenticatedStudentsPercentages() throws Exception {
        Student ownStudent = new Student(
                7, "Student User", null, 3.8, "student@example.com");
        when(studentService.getOwnStudent("student-user")).thenReturn(ownStudent);
        when(columns.read(7)).thenReturn(Map.of("sem1", new BigDecimal("86.50")));

        mockMvc.perform(get("/api/attendance/me").principal(() -> "student-user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.semesterAttendance.sem1").value(86.50));

        verify(studentService).getOwnStudent("student-user");
        verify(columns).read(7);
    }
}
