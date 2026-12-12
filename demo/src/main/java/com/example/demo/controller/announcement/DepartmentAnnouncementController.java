package com.example.demo.controller.announcement;

import com.example.demo.dto.announcement.AnnouncementRequest;
import com.example.demo.dto.announcement.AnnouncementResponse;
import com.example.demo.service.announcement.DepartmentAnnouncementService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/announcements")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentAnnouncementController {

    private final DepartmentAnnouncementService service;

    public DepartmentAnnouncementController(DepartmentAnnouncementService service) {
        this.service = service;
    }

    @GetMapping
    public List<AnnouncementResponse> list(Principal principal) {
        return service.listForDepartment(principal.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnnouncementResponse broadcast(
            @Valid @RequestBody AnnouncementRequest request,
            Principal principal) {
        return service.broadcast(request, principal.getName());
    }
}
