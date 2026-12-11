package com.example.demo.controller.student;

import com.example.demo.dto.student.StudentAccountRequest;
import com.example.demo.dto.student.StudentAccountResponse;
import com.example.demo.service.student.StudentAccountService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/admin/students/{studentId}/account")
@SecurityRequirement(name = "bearerAuth")
public class StudentAccountAdminController {

    private final StudentAccountService studentAccountService;

    public StudentAccountAdminController(
            StudentAccountService studentAccountService) {
        this.studentAccountService = studentAccountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudentAccountResponse createOrLink(
            @PathVariable Integer studentId,
            @Valid @RequestBody StudentAccountRequest request,
            Principal principal) {
        return studentAccountService.createOrLink(
                studentId,
                request,
                principal.getName()
        );
    }
}
