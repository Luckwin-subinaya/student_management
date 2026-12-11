package com.example.demo.model.attendance;

import com.example.demo.model.department.Department;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Entity
@Table(name = "semesters", uniqueConstraints = @UniqueConstraint(
        columnNames = {"department_id", "semester_number", "academic_year"}))
public class Semester {

    public enum Status { IN_PROGRESS, COMPLETED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "semester_number", nullable = false)
    private int semesterNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(name = "academic_year", nullable = false, length = 9)
    private String academicYear;

    private int requiredMonths;

    /** Class working days so far (one number per semester, nothing per student). */
    private Integer totalWorkingDays;

    /** Comma separated month names, e.g. JULY,AUGUST */
    @Column(nullable = false, length = 200)
    private String uploadedMonths = "";

    /** Comma separated student ids, fixed by the first upload. */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String roster = "";

    @Enumerated(EnumType.STRING)
    private Status status = Status.IN_PROGRESS;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime completedAt;

    protected Semester() {
    }

    public Semester(int semesterNumber, Department department,
            String academicYear, int requiredMonths) {
        this.semesterNumber = semesterNumber;
        this.department = department;
        this.academicYear = academicYear;
        this.requiredMonths = requiredMonths;
    }

    private static List<String> split(String value) {
        return value.isEmpty() ? List.of() : Arrays.asList(value.split(","));
    }

    public int totalWorkingDays() {
        return totalWorkingDays == null ? 0 : totalWorkingDays;
    }

    public void addWorkingDays(int days) {
        totalWorkingDays = totalWorkingDays() + days;
    }

    public List<String> months() { return split(uploadedMonths); }

    public List<Integer> rosterIds() {
        return split(roster).stream().map(Integer::valueOf).toList();
    }

    public void recordUpload(String month, List<Integer> studentIds) {
        if (roster.isEmpty()) {
            roster = String.join(",", studentIds.stream().map(String::valueOf).toList());
        }
        uploadedMonths = uploadedMonths.isEmpty() ? month : uploadedMonths + "," + month;
        if (months().size() >= requiredMonths) {
            status = Status.COMPLETED;
            completedAt = LocalDateTime.now();
        }
    }

    public Integer getId() { return id; }
    public int getSemesterNumber() { return semesterNumber; }
    public Department getDepartment() { return department; }
    public String getAcademicYear() { return academicYear; }
    public int getRequiredMonths() { return requiredMonths; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
}
