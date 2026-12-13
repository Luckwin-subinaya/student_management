package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.demo.model.auth.AppUser;
import com.example.demo.model.course.Course;
import com.example.demo.model.course.CourseDepartmentAllocation;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.course.CourseDepartmentAllocationRepository;
import com.example.demo.repository.course.CourseRepository;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.repository.enrollment.CourseEnrollmentRepository;
import com.example.demo.service.course.CourseService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CourseServiceTest {

    private CourseRepository courses;
    private CourseDepartmentAllocationRepository allocations;
    private CourseEnrollmentRepository enrollments;
    private AppUserRepository users;
    private CourseService service;

    @BeforeEach
    void setUp() {
        courses = mock(CourseRepository.class);
        allocations = mock(CourseDepartmentAllocationRepository.class);
        enrollments = mock(CourseEnrollmentRepository.class);
        DepartmentRepository departments = mock(DepartmentRepository.class);
        users = mock(AppUserRepository.class);
        service = new CourseService(courses, allocations, enrollments, departments, users);
    }

    @Test
    void listAvailableCoursesReturnsOnlyCoursesAllocatedToStudentDepartment() {
        Department department = mock(Department.class);
        when(department.getId()).thenReturn(7);
        Student student = mock(Student.class);
        when(student.getDepartment()).thenReturn(department);
        AppUser user = mock(AppUser.class);
        when(user.getRole()).thenReturn("USER");
        when(user.getStudent()).thenReturn(student);
        when(users.findByUsername("student-user")).thenReturn(Optional.of(user));

        Course course = mock(Course.class);
        when(course.getId()).thenReturn(12L);
        when(course.getCode()).thenReturn("CS101");
        when(course.getName()).thenReturn("Foundations of Computing");
        when(course.getTotalSeats()).thenReturn(40);
        CourseDepartmentAllocation allocation = mock(CourseDepartmentAllocation.class);
        when(allocation.getCourse()).thenReturn(course);
        when(allocation.getAllocationPercent()).thenReturn(50);
        when(allocation.getSeatLimit()).thenReturn(20);
        when(allocations
                .findByDepartment_IdAndCourse_ActiveTrueOrderByCourse_NameAsc(7))
                .thenReturn(List.of(allocation));
        when(enrollments.countByCourse_IdAndStudent_Department_Id(12L, 7))
                .thenReturn(3L);
        when(enrollments.existsByCourse_IdAndStudent_Id(12L, 25))
                .thenReturn(true);
        when(student.getId()).thenReturn(25);

        var result = service.listAvailableCourses("student-user");

        assertEquals(1, result.size());
        assertEquals(12L, result.get(0).courseId());
        assertEquals(17, result.get(0).availableSeats());
        assertTrue(result.get(0).enrolled());
        verify(allocations)
                .findByDepartment_IdAndCourse_ActiveTrueOrderByCourse_NameAsc(7);
        verify(courses, never()).findByActiveTrueOrderByNameAsc();
    }
}
