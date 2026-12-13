package com.example.demo.service;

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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SemesterServiceTest {

    @Mock
    private SemesterRepository semesters;

    @Mock
    private AppUserRepository users;

    @Mock
    private StudentRepository students;

    @InjectMocks
    private SemesterService service;

    @Test
    void creatingSemesterAddsItsDynamicColumnForExistingStudents() {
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

        service.create(new SemesterRequest(1, 1, "2026-2027", 6), "dept-admin");

        verify(students).saveAll(List.of(student));
    }
}
