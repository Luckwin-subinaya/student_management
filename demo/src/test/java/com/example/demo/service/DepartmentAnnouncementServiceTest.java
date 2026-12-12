package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.demo.dto.announcement.AnnouncementRequest;
import com.example.demo.model.announcement.DepartmentAnnouncement;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.announcement.DepartmentAnnouncementRepository;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.service.announcement.DepartmentAnnouncementService;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

class DepartmentAnnouncementServiceTest {

    private DepartmentAnnouncementRepository announcements;
    private AppUserRepository users;
    private DepartmentAnnouncementService service;

    @BeforeEach
    void setUp() {
        announcements = mock(DepartmentAnnouncementRepository.class);
        users = mock(AppUserRepository.class);
        service = new DepartmentAnnouncementService(announcements, users);
    }

    @Test
    void departmentAdminBroadcastIsStoredForTheirDepartment() {
        Department department = mock(Department.class);
        when(department.getId()).thenReturn(3);
        when(department.getDepartment()).thenReturn("Science");
        AppUser admin = mock(AppUser.class);
        when(admin.getRole()).thenReturn("DEPARTMENT_ADMIN");
        when(admin.getDepartment()).thenReturn(department);
        when(admin.getUsername()).thenReturn("science-admin");
        when(users.findByUsername("science-admin")).thenReturn(Optional.of(admin));
        when(announcements.save(any(DepartmentAnnouncement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = service.broadcast(
                new AnnouncementRequest("  Exam timetable posted  "),
                "science-admin"
        );

        assertEquals("Exam timetable posted", result.message());
        assertEquals("science-admin", result.postedBy());
        assertEquals("Science", result.departmentName());
        verify(announcements).save(any(DepartmentAnnouncement.class));
    }

    @Test
    void studentOnlyReadsAnnouncementsFromTheirOwnDepartment() {
        Department department = mock(Department.class);
        when(department.getId()).thenReturn(3);
        when(department.getDepartment()).thenReturn("Science");
        Student student = mock(Student.class);
        when(student.getDepartment()).thenReturn(department);
        AppUser user = mock(AppUser.class);
        when(user.getRole()).thenReturn("USER");
        when(user.getStudent()).thenReturn(student);
        when(users.findByUsername("student-user")).thenReturn(Optional.of(user));

        DepartmentAnnouncement announcement = mock(DepartmentAnnouncement.class);
        when(announcement.getDepartment()).thenReturn(department);
        when(announcement.getContent()).thenReturn("Exam timetable posted");
        when(announcement.getPostedBy()).thenReturn("science-admin");
        when(announcement.getCreatedAt()).thenReturn(Instant.parse("2026-12-01T10:00:00Z"));
        when(announcements.findByDepartment_IdOrderByCreatedAtDesc(3))
                .thenReturn(List.of(announcement));

        var results = service.listForDepartment("student-user");

        assertEquals(1, results.size());
        assertEquals("Exam timetable posted", results.get(0).message());
        assertEquals("Science", results.get(0).departmentName());
        verify(announcements).findByDepartment_IdOrderByCreatedAtDesc(3);
    }

    @Test
    void studentCannotBroadcastDepartmentMessages() {
        AppUser user = mock(AppUser.class);
        when(user.getRole()).thenReturn("USER");
        when(users.findByUsername("student-user")).thenReturn(Optional.of(user));

        assertThrows(
                AccessDeniedException.class,
                () -> service.broadcast(
                        new AnnouncementRequest("Do not send"),
                        "student-user"
                )
        );
    }
}
