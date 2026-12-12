package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.controller.student.StudentController;
import com.example.demo.dto.student.StudentResponse;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.exception.StudentAlreadyExistsException;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.model.student.Student;
import com.example.demo.service.student.StudentService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService service;

    @MockitoBean
    private StudentMapper mapper;

    @Test
    void getMyStudentReturnsOnlyTheAuthenticatedStudentRecord() throws Exception {
        Student ownStudent = new Student(
                7, "Student User", null, 3.8, "student@example.com");
        StudentResponse response = new StudentResponse(
                7, "Student User", 2, "Science", 3.8, "student@example.com", "SCI-007");
        when(service.getOwnStudent("student-user")).thenReturn(ownStudent);
        when(mapper.toResponse(ownStudent)).thenReturn(response);

        mockMvc.perform(get("/students/me").principal(() -> "student-user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.registerNumber").value("SCI-007"))
                .andExpect(jsonPath("$.department").value("Science"));

        verify(service).getOwnStudent("student-user");
    }

    @Test
    void postStudentReturnsCreatedStudentResponse() throws Exception {
        Student savedStudent = new Student(null, "Jordan Lee", null, 3.7, "jordan@example.com");
        StudentResponse response =
                new StudentResponse(
                        12, "Jordan Lee", 3, "Science", 3.7, "jordan@example.com", "IT001");

        when(service.addStudent(
                "Jordan Lee", 3, 3.7, "jordan@example.com", "dept-admin",
                "IT001", "Strong-password-123"))
                .thenReturn(savedStudent);
        when(mapper.toResponse(savedStudent)).thenReturn(response);

        mockMvc.perform(post("/students")
                        .principal(() -> "dept-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jordan Lee",
                                  "departmentId": 3,
                                  "cgpa": 3.7,
                                  "email": "jordan@example.com",
                                  "registerNumber": "IT001",
                                  "password": "Strong-password-123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.name").value("Jordan Lee"))
                .andExpect(jsonPath("$.departmentId").value(3))
                .andExpect(jsonPath("$.department").value("Science"))
                .andExpect(jsonPath("$.email").value("jordan@example.com"));

        verify(service).addStudent(
                "Jordan Lee", 3, 3.7, "jordan@example.com", "dept-admin",
                "IT001", "Strong-password-123");
    }

    @Test
    void postStudentWithInvalidEmailReturnsBadRequestWithoutCallingService()
            throws Exception {
        mockMvc.perform(post("/students")
                        .principal(() -> "dept-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jordan Lee",
                                  "departmentId": 3,
                                  "cgpa": 3.7,
                                  "email": "not-an-email",
                                  "registerNumber": "IT001",
                                  "password": "Strong-password-123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(service, never()).addStudent(
                any(String.class),
                any(Integer.class),
                any(Double.class),
                any(String.class),
                any(String.class),
                any(String.class),
                any(String.class)
        );
    }

    @Test
    void postDuplicateStudentReturnsConflict() throws Exception {
        when(service.addStudent(
                "Jordan Lee", 3, 3.7, "jordan@example.com", "dept-admin",
                "IT001", "Strong-password-123"))
                .thenThrow(new StudentAlreadyExistsException(
                        "A student with this email already exists"
                ));

        mockMvc.perform(post("/students")
                        .principal(() -> "dept-admin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Jordan Lee",
                                  "departmentId": 3,
                                  "cgpa": 3.7,
                                  "email": "jordan@example.com",
                                  "registerNumber": "IT001",
                                  "password": "Strong-password-123"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail")
                        .value("A student with this email already exists"));
    }
}
