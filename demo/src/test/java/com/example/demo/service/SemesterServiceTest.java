package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.demo.dto.attendance.SemesterRequest;
import com.example.demo.model.attendance.Semester;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.attendance.SemesterRepository;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.student.StudentRepository;
import com.example.demo.service.attendance.SemesterService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SemesterServiceTest {

    @Test
    void creatingSemesterAddsItsDynamicColumnForExistingStudents() {
        SemesterRepository semesters = org.mockito.Mockito.mock(SemesterRepository.class);
        AppUserRepository users = org.mockito.Mockito.mock(AppUserRepository.class);
        StudentRepository students = org.mockito.Mockito.mock(StudentRepository.class);
        Department department = org.mockito.Mockito.mock(Department.class);
        AppUser admin = org.mockito.Mockito.mock(AppUser.class);
        Student student = new Student(4, "Jordan Lee", department, 3.7, "jordan@example.com");
        when(department.getId()).thenReturn(1);
        when(admin.getRole()).thenReturn("DEPARTMENT_ADMIN");
        when(admin.getDepartment()).thenReturn(department);
        when(users.findByUsername("dept-admin")).thenReturn(Optional.of(admin));
        when(semesters.existsByDepartment_IdAndSemesterNumberAndAcademicYear(
                1, 1, "2026-2027")).thenReturn(false);
        when(semesters.save(any(Semester.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(students.findByDepartment_Id(1)).thenReturn(List.of(student));

        SemesterService service = new SemesterService(semesters, users, students);
        service.create(new SemesterRequest(1, 1, "2026-2027", 6), "dept-admin");

        assertNull(student.getSemesterAttendance().get("Semester 1 (2026-2027)"));
        verify(students).saveAll(List.of(student));
    }
}
