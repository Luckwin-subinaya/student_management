package com.example.demo.model.student;

import com.example.demo.model.attendance.Semester;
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
import java.math.BigDecimal;

@Entity
@Table(name = "student_monthly_attendance", uniqueConstraints = @UniqueConstraint(
        columnNames = {"student_id", "semester_id", "month_name"}))
public class StudentMonthlyAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Column(name = "month_name", nullable = false, length = 20)
    private String month;

    @Column(nullable = false)
    private int workingDays;

    @Column(nullable = false)
    private int presentDays;

    @Column(nullable = false)
    private int cumulativeWorkingDays;

    @Column(nullable = false)
    private int cumulativePresentDays;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal cumulativePercentage;

    protected StudentMonthlyAttendance() {
    }

    public StudentMonthlyAttendance(Student student, Semester semester, String month,
            int workingDays, int presentDays, int cumulativeWorkingDays,
            int cumulativePresentDays, BigDecimal cumulativePercentage) {
        this.student = student;
        this.semester = semester;
        this.month = month;
        this.workingDays = workingDays;
        this.presentDays = presentDays;
        this.cumulativeWorkingDays = cumulativeWorkingDays;
        this.cumulativePresentDays = cumulativePresentDays;
        this.cumulativePercentage = cumulativePercentage;
    }

    public Integer getId() {
        return id;
    }

    public Integer getStudentId() {
        return student.getId();
    }

    public String getMonth() {
        return month;
    }

    public int getCumulativeWorkingDays() {
        return cumulativeWorkingDays;
    }

    public int getCumulativePresentDays() {
        return cumulativePresentDays;
    }

    public BigDecimal getCumulativePercentage() {
        return cumulativePercentage;
    }
}
