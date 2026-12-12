package com.example.demo.repository.announcement;

import com.example.demo.model.announcement.DepartmentAnnouncement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentAnnouncementRepository
        extends JpaRepository<DepartmentAnnouncement, Long> {

    List<DepartmentAnnouncement> findByDepartment_IdOrderByCreatedAtDesc(
            Integer departmentId);
}
