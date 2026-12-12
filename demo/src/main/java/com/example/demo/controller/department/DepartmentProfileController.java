package com.example.demo.controller.department;

import com.example.demo.dto.department.DepartmentResponse;
import com.example.demo.model.department.Department;
import com.example.demo.service.attendance.SemesterService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/department")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentProfileController {

    private final SemesterService semesters;

    public DepartmentProfileController(SemesterService semesters) {
        this.semesters = semesters;
    }

    @GetMapping("/me")
    public DepartmentResponse ownDepartment(Principal principal) {
        Department department = semesters.adminDepartment(principal.getName());
        return new DepartmentResponse(department.getId(), department.getDepartment());
    }
}
