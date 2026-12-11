package com.example.demo.controller;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.controller.department.DepartmentAdminController;
import com.example.demo.dto.department.CreateDepartmentAdminRequest;
import com.example.demo.dto.department.DepartmentAdminResponse;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.service.department.DepartmentAdminService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DepartmentAdminController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class DepartmentAdminControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentAdminService service;

    @Test
    void postAdminPassesAuthenticatedUsernameAndReturnsSafeResponse()
            throws Exception {
        DepartmentAdminResponse response =
                new DepartmentAdminResponse(8L, "jane", 1, "Science");
        when(service.create(
                new CreateDepartmentAdminRequest(
                        "jane", "test-admin-password", 1),
                "root"))
                .thenReturn(response);

        mockMvc.perform(post("/admin/department-admins")
                        .principal(() -> "root")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "jane",
                                  "password": "test-admin-password",
                                  "departmentId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(8))
                .andExpect(jsonPath("$.username").value("jane"))
                .andExpect(jsonPath("$.departmentName").value("Science"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        verify(service).create(
                new CreateDepartmentAdminRequest(
                        "jane", "test-admin-password", 1),
                "root");
    }

    @Test
    void postAdminWithInvalidInputDoesNotCallService() throws Exception {
        mockMvc.perform(post("/admin/department-admins")
                        .principal(() -> "root")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "ja",
                                  "password": "short",
                                  "departmentId": 0
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(
                org.mockito.ArgumentMatchers.any(CreateDepartmentAdminRequest.class),
                org.mockito.ArgumentMatchers.any(String.class));
    }
}
