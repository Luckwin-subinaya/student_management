package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.demo.dto.department.CreateDepartmentRequest;
import com.example.demo.dto.department.DepartmentResponse;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.service.department.DepartmentService;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;

class DepartmentServiceTest {

    private DepartmentRepository departmentRepository;
    private AppUserRepository appUserRepository;
    private DepartmentService service;
    private Department savedDepartment;

    @BeforeEach
    void setUp() {
        departmentRepository = org.mockito.Mockito.mock(DepartmentRepository.class);
        appUserRepository = org.mockito.Mockito.mock(AppUserRepository.class);
        service = new DepartmentService(departmentRepository, appUserRepository);

        AppUser superAdmin = org.mockito.Mockito.mock(AppUser.class);
        when(superAdmin.getRole()).thenReturn("SUPERADMIN");
        when(appUserRepository.findByUsername("root"))
                .thenReturn(Optional.of(superAdmin));

        savedDepartment = org.mockito.Mockito.mock(Department.class);
        when(savedDepartment.getId()).thenReturn(3);
        when(savedDepartment.getDepartment()).thenReturn("Computer Science");
    }

    @Test
    void createTrimsNameAndReturnsDepartmentId() {
        when(departmentRepository.countByDepartmentNameIgnoreCase("Computer Science"))
                .thenReturn(0L);
        when(departmentRepository.save(any(Department.class)))
                .thenReturn(savedDepartment);

        DepartmentResponse response = service.create(
                new CreateDepartmentRequest(" Computer Science "), "root");

        org.mockito.ArgumentCaptor<Department> captor =
                org.mockito.ArgumentCaptor.forClass(Department.class);
        verify(departmentRepository).save(captor.capture());
        assertEquals("Computer Science", captor.getValue().getDepartment());
        assertEquals(3, response.id());
        assertEquals("Computer Science", response.name());
    }

    @Test
    void createRejectsDuplicateNameIgnoringCase() {
        when(departmentRepository.countByDepartmentNameIgnoreCase("Science"))
                .thenReturn(1L);

        assertThrows(
                ResponseStatusException.class,
                () -> service.create(new CreateDepartmentRequest("Science"), "root")
        );

        verify(departmentRepository, never()).save(any(Department.class));
    }

    @Test
    void listRequiresSuperadminAndReturnsDepartments() {
        when(departmentRepository.findAll()).thenReturn(List.of(savedDepartment));

        List<DepartmentResponse> response = service.list("root");

        assertEquals(1, response.size());
        assertEquals(3, response.get(0).id());
        assertEquals("Computer Science", response.get(0).name());
    }

    @Test
    void nonSuperadminCannotCreateDepartment() {
        AppUser regularUser = org.mockito.Mockito.mock(AppUser.class);
        when(regularUser.getRole()).thenReturn("USER");
        when(appUserRepository.findByUsername("user"))
                .thenReturn(Optional.of(regularUser));

        assertThrows(
                AccessDeniedException.class,
                () -> service.create(new CreateDepartmentRequest("Science"), "user")
        );

        verifyNoInteractions(departmentRepository);
    }
}
