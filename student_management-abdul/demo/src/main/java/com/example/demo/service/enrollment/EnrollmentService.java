package com.example.demo.service.enrollment;

import com.example.demo.dto.enrollment.EnrollmentResponse;
import com.example.demo.model.course.Course;
import com.example.demo.model.course.CourseDepartmentAllocation;
import com.example.demo.model.enrollment.CourseEnrollment;
import com.example.demo.model.student.Student;
import com.example.demo.repository.course.CourseDepartmentAllocationRepository;
import com.example.demo.repository.course.CourseRepository;
import com.example.demo.repository.enrollment.CourseEnrollmentRepository;
import com.example.demo.service.course.CourseService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EnrollmentService {

    private final CourseRepository courseRepository;
    private final CourseDepartmentAllocationRepository allocationRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final CourseService courseService;

    public EnrollmentService(
            CourseRepository courseRepository,
            CourseDepartmentAllocationRepository allocationRepository,
            CourseEnrollmentRepository enrollmentRepository,
            CourseService courseService) {
        this.courseRepository = courseRepository;
        this.allocationRepository = allocationRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseService = courseService;
    }

    @Transactional
    public EnrollmentResponse enroll(Long courseId, String username) {
        Student student = courseService.requireStudent(username);

        Course course = courseRepository.findByIdAndActiveTrue(courseId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Active course not found with id " + courseId));

        CourseDepartmentAllocation allocation = allocationRepository
                .findForEnrollment(courseId, student.getDepartment().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "No seats are allocated to your department"));

        if (enrollmentRepository.existsByCourse_IdAndStudent_Id(
                courseId,
                student.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You are already enrolled in this course");
        }

        long enrolledBefore = enrollmentRepository
                .countByCourse_IdAndStudent_Department_Id(
                        courseId,
                        student.getDepartment().getId()
                );

        if (enrolledBefore >= allocation.getSeatLimit()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No seats remain for your department in this course");
        }

        CourseEnrollment enrollment =
                enrollmentRepository.save(new CourseEnrollment(course, student));
        long enrolledAfter = enrolledBefore + 1;

        return new EnrollmentResponse(
                enrollment.getId(),
                course.getId(),
                course.getCode(),
                course.getName(),
                student.getId(),
                student.getDepartment().getDepartment(),
                allocation.getSeatLimit(),
                enrolledAfter,
                allocation.getSeatLimit() - enrolledAfter,
                enrollment.getEnrolledAt()
        );
    }
}
