package com.example.demo.model.course;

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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "course_department_allocations",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"course_id", "department_id"}
        )
)
public class CourseDepartmentAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "allocation_percent", nullable = false)
    private int allocationPercent;

    @Column(name = "seat_limit", nullable = false)
    private int seatLimit;

    protected CourseDepartmentAllocation() {
    }

    public CourseDepartmentAllocation(
            Course course,
            Department department,
            int allocationPercent,
            int seatLimit) {
        this.course = course;
        this.department = department;
        this.allocationPercent = allocationPercent;
        this.seatLimit = seatLimit;
    }

    public Course getCourse() {
        return course;
    }

    public Department getDepartment() {
        return department;
    }

    public int getAllocationPercent() {
        return allocationPercent;
    }

    public int getSeatLimit() {
        return seatLimit;
    }
}
