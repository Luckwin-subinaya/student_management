package com.example.demo.controller.course;

import com.example.demo.dto.course.CourseCreateRequest;
import com.example.demo.service.course.CourseService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/admin/courses")
@SecurityRequirement(name = "bearerAuth")
public class AdminCourseController {

    private final CourseService courseService;

    public AdminCourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createCourse(
            @Valid @RequestBody CourseCreateRequest request,
            Principal principal) {
        courseService.createCourse(request, principal.getName());
    }
}
