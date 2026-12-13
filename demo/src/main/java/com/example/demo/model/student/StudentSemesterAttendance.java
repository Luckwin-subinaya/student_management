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
import java.math.RoundingMode;

@Entity
@Table(name = "student_semester_attendance", uniqueConstraints = @UniqueConstraint(
        columnNames = {"student_id", "semester_id"}))
public class StudentSemesterAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Column(precision = 12, scale = 8,nullable = false)
    private BigDecimal percentage;

    protected StudentSemesterAttendance() {
    }

    public StudentSemesterAttendance(
            Student student, Semester semester, BigDecimal percentage) {
        this.student = student;
        this.semester = semester;
        this.percentage = percentage;
    }

    public void addMonthlyPercentage(BigDecimal monthlyPercentage, int previousMonths) {
        if (percentage == null) {
            if (previousMonths != 0) {
                throw new IllegalStateException(
                        "Attendance percentage is missing for a previously uploaded semester");
            }
            percentage = monthlyPercentage;
            return;
        }
        if (previousMonths < 1) {
            throw new IllegalArgumentException("Previous month count must be positive");
        }
        percentage = percentage.multiply(BigDecimal.valueOf(previousMonths))
                .add(monthlyPercentage)
                .divide(BigDecimal.valueOf(previousMonths + 1), 8, RoundingMode.HALF_UP);
    }

    public Semester getSemester() {
        return semester;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }
}
