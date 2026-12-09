package com.example.demo.service.department;

import com.example.demo.dto.department.CreateDepartmentRequest;
import com.example.demo.dto.department.DepartmentResponse;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.department.DepartmentRepository;

import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DepartmentService {

    private static final String SUPERADMIN_ROLE = "SUPERADMIN";

    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;

    public DepartmentService(
            DepartmentRepository departmentRepository,
            AppUserRepository appUserRepository) {
        this.departmentRepository = departmentRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public DepartmentResponse create(
            CreateDepartmentRequest request, String actorUsername) {
        requireSuperadmin(actorUsername);

        String departmentName = request.name().trim();
        if (departmentRepository.countByDepartmentNameIgnoreCase(departmentName) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Department name already exists");
        }

        Department department = departmentRepository.save(
                new Department(departmentName));
        return toResponse(department);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> list(String actorUsername) {
        requireSuperadmin(actorUsername);
        return departmentRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void requireSuperadmin(String username) {
        AppUser actor = username == null
                ? null
                : appUserRepository.findByUsername(
                        username.trim().toLowerCase(Locale.ROOT)).orElse(null);
        if (actor == null || !SUPERADMIN_ROLE.equals(actor.getRole())) {
            throw new AccessDeniedException(
                    "Only the superadmin can manage departments");
        }
    }

    private DepartmentResponse toResponse(Department department) {
        return new DepartmentResponse(
                department.getId(),
                department.getDepartment());
    }
}
