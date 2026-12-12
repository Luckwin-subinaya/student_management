package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.demo.dto.UpdateDepartmentAdminRequest;
import com.example.demo.dto.department.CreateDepartmentAdminRequest;
import com.example.demo.dto.department.DepartmentAdminResponse;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.auth.RefreshTokenRepository;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.service.department.DepartmentAdminService;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

class DepartmentAdminServiceTest {

    private AppUserRepository appUserRepository;
    private DepartmentRepository departmentRepository;
    private RefreshTokenRepository refreshTokenRepository;
    private PasswordEncoder passwordEncoder;
    private DepartmentAdminService service;
    private AppUser superAdmin;
    private Department department;

    @BeforeEach
    void setUp() {
        appUserRepository = org.mockito.Mockito.mock(AppUserRepository.class);
        departmentRepository = org.mockito.Mockito.mock(DepartmentRepository.class);
        refreshTokenRepository = org.mockito.Mockito.mock(RefreshTokenRepository.class);
        passwordEncoder = org.mockito.Mockito.mock(PasswordEncoder.class);
        service = new DepartmentAdminService(
                appUserRepository,
                departmentRepository,
                refreshTokenRepository,
                passwordEncoder
        );

        superAdmin = org.mockito.Mockito.mock(AppUser.class);
        when(superAdmin.getRole()).thenReturn("SUPERADMIN");
        when(appUserRepository.findByUsername("root"))
                .thenReturn(Optional.of(superAdmin));

        department = org.mockito.Mockito.mock(Department.class);
        when(department.getId()).thenReturn(1);
        when(department.getDepartment()).thenReturn("Science");
    }

    @Test
    void createAssignsDepartmentAdminRoleAndEncodesPassword() {
        when(appUserRepository.existsByUsername("jane"))
                .thenReturn(false);
        when(departmentRepository.findById(1))
                .thenReturn(Optional.of(department));
        when(passwordEncoder.encode("test-admin-password"))
                .thenReturn("encoded-password");
        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> {
                    AppUser savedAdmin = invocation.getArgument(0);
                    ReflectionTestUtils.setField(savedAdmin, "id", 1L);
                    return savedAdmin;
                });

        DepartmentAdminResponse response = service.create(
                new CreateDepartmentAdminRequest(
                        " Jane ", "test-admin-password", 1),
                "root"
        );

        org.mockito.ArgumentCaptor<AppUser> captor =
                org.mockito.ArgumentCaptor.forClass(AppUser.class);
        verify(appUserRepository).save(captor.capture());
        AppUser savedAdmin = captor.getValue();
        assertEquals("jane", savedAdmin.getUsername());
        assertEquals("DEPARTMENT_ADMIN", savedAdmin.getRole());
        assertEquals(department, savedAdmin.getDepartment());
        assertEquals("encoded-password", savedAdmin.getPasswordHash());
        assertEquals("jane", response.username());
        assertEquals(1, response.departmentId());
        verify(passwordEncoder).encode("test-admin-password");
    }

    @Test
    void listReturnsOnlyDepartmentAdminResponseFields() {
        AppUser departmentAdmin = departmentAdmin(8L, "jane");
        when(appUserRepository.findAllByRole("DEPARTMENT_ADMIN"))
                .thenReturn(List.of(departmentAdmin));

        List<DepartmentAdminResponse> result = service.list("root");

        assertEquals(1, result.size());
        assertEquals(8L, result.get(0).id());
        assertEquals("jane", result.get(0).username());
        assertEquals(1, result.get(0).departmentId());
        assertEquals("Science", result.get(0).departmentName());
    }

    @Test
    void updateReassignsDepartmentAndChangesPasswordWhenProvided() {
        AppUser departmentAdmin = departmentAdmin(8L, "jane");
        Department otherDepartment = org.mockito.Mockito.mock(Department.class);
        when(otherDepartment.getId()).thenReturn(2);
        when(otherDepartment.getDepartment()).thenReturn("Arts");
        when(appUserRepository.findById(8L))
                .thenReturn(Optional.of(departmentAdmin));
        when(departmentRepository.findById(2))
                .thenReturn(Optional.of(otherDepartment));
        when(passwordEncoder.encode("new-admin-password"))
                .thenReturn("new-encoded-password");
        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        DepartmentAdminResponse response = service.update(
                8L,
                new UpdateDepartmentAdminRequest(2, "new-admin-password"),
                "root"
        );

        assertEquals(otherDepartment, departmentAdmin.getDepartment());
        assertEquals("new-encoded-password", departmentAdmin.getPasswordHash());
        assertEquals(2, response.departmentId());
        verify(passwordEncoder).encode("new-admin-password");
    }

    @Test
    void deleteRemovesRefreshTokensBeforeAdminAccount() {
        AppUser departmentAdmin = departmentAdmin(8L, "jane");
        when(appUserRepository.findById(8L))
                .thenReturn(Optional.of(departmentAdmin));

        service.delete(8L, "root");

        verify(refreshTokenRepository).deleteAllByAppUser_Id(8L);
        verify(appUserRepository).delete(departmentAdmin);
    }

    @Test
    void nonSuperadminCannotManageDepartmentAdmins() {
        AppUser departmentAdmin = org.mockito.Mockito.mock(AppUser.class);
        when(departmentAdmin.getRole()).thenReturn("DEPARTMENT_ADMIN");
        when(appUserRepository.findByUsername("dept-admin"))
                .thenReturn(Optional.of(departmentAdmin));

        assertThrows(
                AccessDeniedException.class,
                () -> service.list("dept-admin")
        );

        verifyNoInteractions(departmentRepository, refreshTokenRepository);
        verify(appUserRepository, never()).findAllByRole("DEPARTMENT_ADMIN");
    }

    private AppUser departmentAdmin(Long id, String username) {
        AppUser departmentAdmin = new AppUser(username, "password-hash");
        departmentAdmin.setRole("DEPARTMENT_ADMIN");
        departmentAdmin.setDepartment(department);
        ReflectionTestUtils.setField(departmentAdmin, "id", id);
        return departmentAdmin;
    }
}
