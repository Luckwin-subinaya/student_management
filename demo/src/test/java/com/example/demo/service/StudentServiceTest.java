package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.demo.exception.StudentAlreadyExistsException;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.repository.student.StudentRepository;
import com.example.demo.service.student.StudentService;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class StudentServiceTest {

    private StudentRepository repository;
    private DepartmentRepository departmentRepository;
    private StudentService service;

    @BeforeEach
    void setUp() {
        repository = org.mockito.Mockito.mock(StudentRepository.class);
        departmentRepository = org.mockito.Mockito.mock(DepartmentRepository.class);
        service = new StudentService(repository, departmentRepository);
    }

    @Test
    void addStudentSavesTrimmedNameAndEmailWhenNeitherExists() {
        Department department = new Department("Computer Science");
        when(repository.existsByNameIgnoreCase("Alex Smith")).thenReturn(false);
        when(repository.existsByEmailIgnoreCase("alex@example.com")).thenReturn(false);
        when(departmentRepository.findById(1)).thenReturn(Optional.of(department));
        when(repository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Student result = service.addStudent(
                " Aliya",
                1,
                8.3,
                " aliya@example.com "
        );

        ArgumentCaptor<Student> studentCaptor = ArgumentCaptor.forClass(Student.class);
        verify(repository).save(studentCaptor.capture());
        assertEquals("Aliya", studentCaptor.getValue().getName());
        assertEquals("aliya@example.com", studentCaptor.getValue().getEmail());
        assertEquals(department, result.getDepartment());
    }

    @Test
    void addStudentRejectsDuplicateName() {
        when(repository.existsByNameIgnoreCase("Aliya")).thenReturn(true);

        assertThrows(
                StudentAlreadyExistsException.class,
                () -> service.addStudent(" Aliya", 1, 8.3, "aliya@example.com")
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
                () -> service.addStudent("Aliya", 1, 8.3, " aliya@example.com ")
        );

        verify(repository, never()).save(any(Student.class));
        verifyNoInteractions(departmentRepository);
    }
}
