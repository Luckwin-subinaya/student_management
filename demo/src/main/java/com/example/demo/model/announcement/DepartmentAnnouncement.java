package com.example.demo.model.announcement;

import com.example.demo.model.department.Department;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "department_announcements")
public class DepartmentAnnouncement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(nullable = false, length = 1000)
    private String content;

    @Column(nullable = false, length = 80)
    private String postedBy;

    @Column(nullable = false)
    private Instant createdAt;

    protected DepartmentAnnouncement() {
    }

    public DepartmentAnnouncement(Department department, String content, String postedBy) {
        this.department = department;
        this.content = content;
        this.postedBy = postedBy;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Department getDepartment() {
        return department;
    }

    public String getContent() {
        return content;
    }

    public String getPostedBy() {
        return postedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
