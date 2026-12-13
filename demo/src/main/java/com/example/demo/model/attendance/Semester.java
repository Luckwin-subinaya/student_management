package com.example.demo.model.attendance;

import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import jakarta.persistence.*;
import java.time.LocalDateTime;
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

    @OneToMany(mappedBy = "semester", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<SemesterMonthUpload> monthUploads = new java.util.ArrayList<>();

    @OneToMany(mappedBy = "semester", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<SemesterStudentRoster> studentRoster = new java.util.ArrayList<>();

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

    public int totalWorkingDays() {
        return totalWorkingDays == null ? 0 : totalWorkingDays;
    }

    public void addWorkingDays(int days) {
        totalWorkingDays = totalWorkingDays() + days;
    }

    public List<String> months() {
        return monthUploads.stream().map(SemesterMonthUpload::getMonth).toList();
    }

    public List<Integer> rosterIds() {
        return studentRoster.stream().map(SemesterStudentRoster::getStudentId).toList();
    }

    public void recordUpload(String month, List<Student> students) {
        if (studentRoster.isEmpty()) {
            students.forEach(student ->
                    studentRoster.add(new SemesterStudentRoster(this, student)));
        }
        monthUploads.add(new SemesterMonthUpload(this, month));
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
