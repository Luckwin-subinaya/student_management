package com.example.demo.controller;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.demo.controller.department.DepartmentController;
import com.example.demo.dto.department.CreateDepartmentRequest;
import com.example.demo.dto.department.DepartmentResponse;
import com.example.demo.exception.GlobalExceptionHandler;
import com.example.demo.service.department.DepartmentService;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = DepartmentController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class DepartmentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DepartmentService service;

    @Test
    void postDepartmentPassesAuthenticatedUsernameAndReturnsCreatedDepartment()
            throws Exception {
        when(service.create(new CreateDepartmentRequest("Science"), "root"))
                .thenReturn(new DepartmentResponse(3, "Science"));

        mockMvc.perform(post("/admin/departments")
                        .principal(() -> "root")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Science"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Science"));

        verify(service).create(new CreateDepartmentRequest("Science"), "root");
    }

    @Test
    void postDepartmentRejectsBlankNameBeforeCallingService() throws Exception {
        mockMvc.perform(post("/admin/departments")
                        .principal(() -> "root")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":" "}
                                """))
                .andExpect(status().isBadRequest());

        verify(service, never()).create(
                org.mockito.ArgumentMatchers.any(CreateDepartmentRequest.class),
                org.mockito.ArgumentMatchers.any(String.class));
    }

    @Test
    void getDepartmentsPassesAuthenticatedUsername() throws Exception {
        when(service.list("root"))
                .thenReturn(List.of(new DepartmentResponse(3, "Science")));

        mockMvc.perform(get("/admin/departments").principal(() -> "root"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(3))
                .andExpect(jsonPath("$[0].name").value("Science"));

        verify(service).list("root");
    }
}
