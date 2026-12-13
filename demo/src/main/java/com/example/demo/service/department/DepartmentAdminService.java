package com.example.demo.service.department;

import com.example.demo.dto.UpdateDepartmentAdminRequest;
import com.example.demo.dto.department.CreateDepartmentAdminRequest;
import com.example.demo.dto.department.DepartmentAdminResponse;
import com.example.demo.exception.DepartmentNotFoundException;
import com.example.demo.exception.PasswordTooLongException;
import com.example.demo.exception.UsernameAlreadyExistsException;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.auth.RefreshTokenRepository;
import com.example.demo.repository.department.DepartmentRepository;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DepartmentAdminService {

    private static final String SUPERADMIN_ROLE = "SUPERADMIN";
    private static final String DEPARTMENT_ADMIN_ROLE = "DEPARTMENT_ADMIN";

    private final AppUserRepository appUserRepository;
    private final DepartmentRepository departmentRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;

    public DepartmentAdminService(
            AppUserRepository appUserRepository,
            DepartmentRepository departmentRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.departmentRepository = departmentRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public DepartmentAdminResponse create(
            CreateDepartmentAdminRequest request, String actorUsername) {
        requireSuperadmin(actorUsername);

        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (appUserRepository.existsByUsername(email)) {
            throw new UsernameAlreadyExistsException("Email is already in use");
        }
        validatePassword(request.password());

        Department department = findDepartment(request.departmentId());

        AppUser departmentAdmin = new AppUser(
                email,
                passwordEncoder.encode(request.password())
        );
        departmentAdmin.setEmail(email);
        departmentAdmin.setRole(DEPARTMENT_ADMIN_ROLE);
        departmentAdmin.setDepartment(department);

        return toResponse(appUserRepository.save(departmentAdmin));
    }

    @Transactional(readOnly = true)
    public List<DepartmentAdminResponse> list(String actorUsername) {
        requireSuperadmin(actorUsername);
        return appUserRepository.findAllByRole(DEPARTMENT_ADMIN_ROLE)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public DepartmentAdminResponse update(
            Long adminId,
            UpdateDepartmentAdminRequest request,
            String actorUsername) {
        requireSuperadmin(actorUsername);
        AppUser departmentAdmin = findDepartmentAdmin(adminId);
        Department department = findDepartment(request.departmentId());
        departmentAdmin.setDepartment(department);

        if (request.newPassword() != null) {
            validatePassword(request.newPassword());
            departmentAdmin.setPasswordHash(
                    passwordEncoder.encode(request.newPassword()));
        }

        return toResponse(appUserRepository.save(departmentAdmin));
    }

    @Transactional
    public void delete(Long adminId, String actorUsername) {
        requireSuperadmin(actorUsername);
        AppUser departmentAdmin = findDepartmentAdmin(adminId);
        refreshTokenRepository.deleteAllByAppUser_Id(departmentAdmin.getId());
        appUserRepository.delete(departmentAdmin);
    }

    private void requireSuperadmin(String username) {
        AppUser actor = username == null
                ? null
                : appUserRepository.findByUsername(username).orElse(null);
        if (actor == null || !SUPERADMIN_ROLE.equals(actor.getRole())) {
            throw new AccessDeniedException(
                    "Only the superadmin can manage department admins");
        }
    }

    private AppUser findDepartmentAdmin(Long adminId) {
        AppUser departmentAdmin = appUserRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Department admin not found"));
        if (!DEPARTMENT_ADMIN_ROLE.equals(departmentAdmin.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Department admin not found");
        }
        return departmentAdmin;
    }

    private Department findDepartment(Integer departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id " + departmentId));
    }

    private DepartmentAdminResponse toResponse(AppUser departmentAdmin) {
        Department department = departmentAdmin.getDepartment();
        if (department == null) {
            throw new IllegalStateException(
                    "Department admin account has no assigned department");
        }
        return new DepartmentAdminResponse(
                departmentAdmin.getId(),
                departmentAdmin.getUsername(),
                department.getId(),
                department.getDepartment()
        );
    }

    private void validatePassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Password is required");
        }
        if (rawPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new PasswordTooLongException(
                    "Password must not exceed 72 UTF-8 bytes");
        }
    }
}
