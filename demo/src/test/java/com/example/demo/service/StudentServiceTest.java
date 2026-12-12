package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.demo.exception.StudentAlreadyExistsException;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.attendance.SemesterRepository;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.repository.student.StudentRepository;
import com.example.demo.service.student.StudentService;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

class StudentServiceTest {

    private StudentRepository repository;
    private DepartmentRepository departmentRepository;
    private AppUserRepository appUserRepository;
    private SemesterRepository semesterRepository;
    private StudentService service;
    private AppUser departmentAdmin;
    private Department assignedDepartment;
    private Department otherDepartment;

    @BeforeEach
    void setUp() {
        repository = org.mockito.Mockito.mock(StudentRepository.class);
        departmentRepository = org.mockito.Mockito.mock(DepartmentRepository.class);
        appUserRepository = org.mockito.Mockito.mock(AppUserRepository.class);
        semesterRepository = org.mockito.Mockito.mock(SemesterRepository.class);
        service = new StudentService(
                repository, departmentRepository, appUserRepository, semesterRepository);

        assignedDepartment = org.mockito.Mockito.mock(Department.class);
        when(assignedDepartment.getId()).thenReturn(1);
        otherDepartment = org.mockito.Mockito.mock(Department.class);
        when(otherDepartment.getId()).thenReturn(2);

        departmentAdmin = org.mockito.Mockito.mock(AppUser.class);
        when(departmentAdmin.getRole()).thenReturn("DEPARTMENT_ADMIN");
        when(departmentAdmin.getDepartment()).thenReturn(assignedDepartment);
        when(appUserRepository.findByUsername("dept-admin"))
                .thenReturn(Optional.of(departmentAdmin));
    }

    @Test
    void addStudentSavesTrimmedNameAndEmailWhenDepartmentHasCapacity() {
        when(departmentRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(assignedDepartment));
        when(repository.countByDepartment_Id(1)).thenReturn(49L);
        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = service.addStudent(
                " Aliya",
                1,
                8.3,
                " aliya@example.com ",
                " ab-101 ",
                "dept-admin"
        );

        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(repository).save(studentCaptor.capture());
        assertEquals("Aliya", studentCaptor.getValue().getName());
        assertEquals("aliya@example.com", studentCaptor.getValue().getEmail());
        assertEquals("AB-101", studentCaptor.getValue().getRegisterNumber());
        assertEquals(assignedDepartment, result.getDepartment());
    }

    @Test
    void addStudentRejectsDuplicateName() {
        when(repository.existsByNameIgnoreCase("Aliya")).thenReturn(true);

        assertThrows(
                StudentAlreadyExistsException.class,
                () -> service.addStudent(
                        " Aliya", 1, 8.3, "aliya@example.com", "AB-101", "dept-admin")
        );

        verify(repository, never()).save(any(Student.class));
        verifyNoInteractions(departmentRepository);
    }

    @Test
    void addStudentRejectsDuplicateEmail() {
        when(repository.existsByNameIgnoreCase("Aliya")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("aliya@example.com")).thenReturn(true);

        assertThrows(
                StudentAlreadyExistsException.class,
                () -> service.addStudent(
                        "Aliya", 1, 8.3, " aliya@example.com ", "AB-101", "dept-admin")
        );

        verify(repository, never()).save(any(Student.class));
        verifyNoInteractions(departmentRepository);
    }

    @Test
    void addStudentRejectsDuplicateRegisterNumber() {
        when(repository.existsByNameIgnoreCase("Aliya")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("aliya@example.com")).thenReturn(false);
        when(repository.existsByRegisterNumberIgnoreCase("AB-101")).thenReturn(true);

        assertThrows(
                StudentAlreadyExistsException.class,
                () -> service.addStudent(
                        "Aliya", 1, 8.3, "aliya@example.com", "ab-101", "dept-admin")
        );

        verify(repository, never()).save(any(Student.class));
        verifyNoInteractions(departmentRepository);
    }

    @Test
    void addStudentRejectsDepartmentAtCapacity() {
        when(departmentRepository.findByIdForUpdate(1))
                .thenReturn(Optional.of(assignedDepartment));
        when(repository.countByDepartment_Id(1)).thenReturn(50L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.addStudent(
                        "Aliya", 1, 8.3, "aliya@example.com", "AB-101", "dept-admin")
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void addStudentRejectsAnotherDepartment() {
        assertThrows(
                AccessDeniedException.class,
                () -> service.addStudent(
                        "Aliya", 2, 8.3, "aliya@example.com", "AB-101", "dept-admin")
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(departmentRepository);
    }

    @Test
    void getAllStudentsUsesOnlyAdminsAssignedDepartment() {
        service.getAllStudents("dept-admin");

        verify(repository).findByDepartment_Id(1);
        verify(repository, never()).findAll();
    }

    @Test
    void regularUserRetainsStudentReadAccess() {
        AppUser user = org.mockito.Mockito.mock(AppUser.class);
        when(user.getRole()).thenReturn("USER");
        when(appUserRepository.findByUsername("user")).thenReturn(Optional.of(user));

        service.getAllStudents("user");

        verify(repository).findAll();
    }

    @Test
    void getStudentRejectsStudentOutsideAdminsDepartment() {
        Student student = new Student(
                4, "Jordan Lee", otherDepartment, 3.7, "jordan@example.com");
        when(repository.findById(4)).thenReturn(Optional.of(student));

        assertThrows(
                StudentNotFoundException.class,
                () -> service.getStudentbyID(4, "dept-admin")
        );
    }

    @Test
    void regularUserCannotAddStudents() {
        AppUser user = org.mockito.Mockito.mock(AppUser.class);
        when(user.getRole()).thenReturn("USER");
        when(appUserRepository.findByUsername("user")).thenReturn(Optional.of(user));

        assertThrows(
                AccessDeniedException.class,
                () -> service.addStudent(
                        "Aliya", 1, 8.3, "aliya@example.com", "AB-101", "user")
        );

        verifyNoInteractions(repository);
        verifyNoInteractions(departmentRepository);
    }

    @Test
    void superAdminCannotAccessStudentRecords() {
        AppUser superAdmin = org.mockito.Mockito.mock(AppUser.class);
        when(superAdmin.getRole()).thenReturn("SUPERADMIN");
        when(appUserRepository.findByUsername("root"))
                .thenReturn(Optional.of(superAdmin));

        assertThrows(
                AccessDeniedException.class,
                () -> service.getAllStudents("root")
        );

        verifyNoInteractions(repository);
    }

    @Test
    void updateStudentRejectsTransferIntoDepartmentAtCapacity() {
        Student student = new Student(
                4, "Jordan Lee", assignedDepartment, 3.7, "jordan@example.com");
        when(repository.findById(4)).thenReturn(Optional.of(student));
        when(departmentRepository.findByIdForUpdate(2))
                .thenReturn(Optional.of(otherDepartment));
        when(repository.countByDepartment_Id(2)).thenReturn(50L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateStudent(
                        4,
                        "Jordan Lee",
                        2,
                        3.8,
                        "jordan@example.com",
                        "JL-004",
                        "dept-admin")
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(repository, never()).save(any(Student.class));
    }

    @Test
    void updateStudentAllowsTransferWhenTargetHasCapacity() {
        Student student = new Student(
                4, "Jordan Lee", assignedDepartment, 3.7, "jordan@example.com");
        when(repository.findById(4)).thenReturn(Optional.of(student));
        when(departmentRepository.findByIdForUpdate(2))
                .thenReturn(Optional.of(otherDepartment));
        when(repository.countByDepartment_Id(2)).thenReturn(49L);
        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = service.updateStudent(
                4,
                "Jordan Lee",
                2,
                3.8,
                "jordan@example.com",
                "JL-004",
                "dept-admin"
        );

        assertEquals(otherDepartment, result.getDepartment());
    }
}
