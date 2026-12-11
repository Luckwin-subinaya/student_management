package com.example.demo.controller.department;

import com.example.demo.dto.UpdateDepartmentAdminRequest;
import com.example.demo.dto.department.CreateDepartmentAdminRequest;
import com.example.demo.dto.department.DepartmentAdminResponse;
import com.example.demo.service.department.DepartmentAdminService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/department-admins")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentAdminController {

    private final DepartmentAdminService service;

    public DepartmentAdminController(DepartmentAdminService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentAdminResponse create(
            @Valid @RequestBody CreateDepartmentAdminRequest request,
            Principal principal) {
        return service.create(request, principal.getName());
    }

    @GetMapping
    public List<DepartmentAdminResponse> list(Principal principal) {
        return service.list(principal.getName());
    }

    @PutMapping("/{adminId}")
    public DepartmentAdminResponse update(
            @PathVariable Long adminId,
            @Valid @RequestBody UpdateDepartmentAdminRequest request,
            Principal principal) {
        return service.update(adminId, request, principal.getName());
    }

    @DeleteMapping("/{adminId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long adminId, Principal principal) {
        service.delete(adminId, principal.getName());
    }
}
