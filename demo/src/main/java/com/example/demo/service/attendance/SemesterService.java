package com.example.demo.service.attendance;

import com.example.demo.dto.attendance.SemesterRequest;
import com.example.demo.exception.AttendanceException;
import com.example.demo.model.attendance.Semester;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.repository.attendance.SemesterRepository;
import com.example.demo.repository.auth.AppUserRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SemesterService {

    private final SemesterRepository semesters;
    private final AppUserRepository users;

    public SemesterService(SemesterRepository semesters, AppUserRepository users) {
        this.semesters = semesters;
        this.users = users;
    }

    public Department adminDepartment(String username) {
        AppUser actor = users.findByUsername(username)
                .orElseThrow(() -> new AccessDeniedException("User not found"));
        if (!"DEPARTMENT_ADMIN".equals(actor.getRole()) || actor.getDepartment() == null) {
            throw new AccessDeniedException("A department admin account is required");
        }
        return actor.getDepartment();
    }

    public void checkOwnDepartment(Integer departmentId, String username) {
        if (!Objects.equals(adminDepartment(username).getId(), departmentId)) {
            throw new AccessDeniedException("You can only manage your own department");
        }
    }

    @Transactional
    public Semester create(SemesterRequest request, String username) {
        checkOwnDepartment(request.departmentId(), username);
        String[] years = request.academicYear().split("-");
        if (Integer.parseInt(years[1]) != Integer.parseInt(years[0]) + 1) {
            throw new AttendanceException(HttpStatus.BAD_REQUEST,
                    "Academic year must be consecutive, e.g. 2026-2027");
        }
        if (semesters.existsByDepartment_IdAndSemesterNumberAndAcademicYear(
                request.departmentId(), request.semesterNumber(), request.academicYear())) {
            throw new AttendanceException(HttpStatus.CONFLICT,
                    "This semester already exists for the department and year");
        }
        return semesters.save(new Semester(request.semesterNumber(),
                adminDepartment(username), request.academicYear(), request.requiredMonths()));
    }

    public List<Semester> list(String username) {
        return semesters.findByDepartment_IdOrderByAcademicYearDescSemesterNumberAsc(
                adminDepartment(username).getId());
    }

    public Semester get(Integer id, String username) {
        Semester semester = semesters.findById(id).orElseThrow(() ->
                new AttendanceException(HttpStatus.NOT_FOUND, "Semester not found"));
        checkOwnDepartment(semester.getDepartment().getId(), username);
        return semester;
    }
}