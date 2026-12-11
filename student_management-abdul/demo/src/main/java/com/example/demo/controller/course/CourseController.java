package com.example.demo.controller.course;

import com.example.demo.dto.course.CourseAvailabilityResponse;
import com.example.demo.dto.enrollment.EnrollmentResponse;
import com.example.demo.service.course.CourseService;
import com.example.demo.service.enrollment.EnrollmentService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/courses")
@SecurityRequirement(name = "bearerAuth")
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    public CourseController(
            CourseService courseService,
            EnrollmentService enrollmentService) {
        this.courseService = courseService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public List<CourseAvailabilityResponse> getCourses(
            Authentication authentication) {
        return courseService.listAvailableCourses(authentication.getName());
    }

    @PostMapping("/{courseId}/enroll")
    @ResponseStatus(HttpStatus.CREATED)
    public EnrollmentResponse enroll(
            @PathVariable Long courseId,
            Authentication authentication) {
        return enrollmentService.enroll(courseId, authentication.getName());
    }
}
