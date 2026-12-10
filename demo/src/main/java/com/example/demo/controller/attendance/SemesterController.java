package com.example.demo.controller.attendance;

import com.example.demo.dto.attendance.*;
import com.example.demo.service.attendance.AttendanceCsvService;
import com.example.demo.service.attendance.SemesterService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/semesters")
@SecurityRequirement(name = "bearerAuth")
public class SemesterController {

    private final SemesterService semesters;
    private final AttendanceCsvService csv;

    public SemesterController(SemesterService semesters, AttendanceCsvService csv) {
        this.semesters = semesters;
        this.csv = csv;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SemesterResponse create(@Valid @RequestBody SemesterRequest request, Principal p) {
        return SemesterResponse.from(semesters.create(request, p.getName()));
    }

    @GetMapping
    public List<SemesterResponse> list(Principal p) {
        return semesters.list(p.getName()).stream().map(SemesterResponse::from).toList();
    }

    @GetMapping("/{id}")
    public SemesterResponse get(@PathVariable Integer id, Principal p) {
        return SemesterResponse.from(semesters.get(id, p.getName()));
    }

    @GetMapping("/department/{departmentId}")
    public List<SemesterResponse> byDepartment(@PathVariable Integer departmentId, Principal p) {
        semesters.checkOwnDepartment(departmentId, p.getName());
        return list(p);
    }

    @GetMapping("/{id}/progress")
    public SemesterResponse progress(@PathVariable Integer id, Principal p) {
        return get(id, p);
    }

    @GetMapping("/{id}/uploaded-months")
    public List<String> uploadedMonths(@PathVariable Integer id, Principal p) {
        return semesters.get(id, p.getName()).months();
    }

    @PostMapping(value = "/{id}/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AttendanceUploadResponse upload(@PathVariable Integer id,
                                           @RequestParam String month, @RequestParam("file") MultipartFile file, Principal p) {
        return csv.upload(id, month, file, p.getName());
    }
}