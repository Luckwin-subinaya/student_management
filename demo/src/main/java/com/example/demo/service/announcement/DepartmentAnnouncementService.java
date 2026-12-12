package com.example.demo.service.announcement;

import com.example.demo.dto.announcement.AnnouncementRequest;
import com.example.demo.dto.announcement.AnnouncementResponse;
import com.example.demo.model.announcement.DepartmentAnnouncement;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.announcement.DepartmentAnnouncementRepository;
import com.example.demo.repository.auth.AppUserRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DepartmentAnnouncementService {

    private static final String STUDENT_ROLE = "USER";
    private static final String DEPARTMENT_ADMIN_ROLE = "DEPARTMENT_ADMIN";

    private final DepartmentAnnouncementRepository announcements;
    private final AppUserRepository users;

    public DepartmentAnnouncementService(
            DepartmentAnnouncementRepository announcements,
            AppUserRepository users) {
        this.announcements = announcements;
        this.users = users;
    }

    @Transactional
    public AnnouncementResponse broadcast(
            AnnouncementRequest request, String username) {
        AppUser admin = findUser(username);
        if (!DEPARTMENT_ADMIN_ROLE.equals(admin.getRole())
                || admin.getDepartment() == null) {
            throw new AccessDeniedException(
                    "A department admin account is required to broadcast messages");
        }

        DepartmentAnnouncement saved = announcements.save(
                new DepartmentAnnouncement(
                        admin.getDepartment(),
                        request.message().trim(),
                        admin.getUsername()
                )
        );
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> listForDepartment(String username) {
        AppUser reader = findUser(username);
        Department department = departmentForReader(reader);
        return announcements
                .findByDepartment_IdOrderByCreatedAtDesc(department.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private Department departmentForReader(AppUser reader) {
        if (DEPARTMENT_ADMIN_ROLE.equals(reader.getRole())) {
            if (reader.getDepartment() == null) {
                throw new AccessDeniedException(
                        "Department admin is not assigned to a department");
            }
            return reader.getDepartment();
        }

        if (STUDENT_ROLE.equals(reader.getRole())) {
            Student student = reader.getStudent();
            if (student == null || student.getDepartment() == null) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Account is not linked to a student department");
            }
            return student.getDepartment();
        }

        throw new AccessDeniedException(
                "Only students and department admins can view department messages");
    }

    private AppUser findUser(String username) {
        return users.findByUsername(username.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new AccessDeniedException(
                        "Authenticated user was not found"));
    }

    private AnnouncementResponse toResponse(DepartmentAnnouncement announcement) {
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getContent(),
                announcement.getPostedBy(),
                announcement.getDepartment().getDepartment(),
                announcement.getCreatedAt()
        );
    }
}
