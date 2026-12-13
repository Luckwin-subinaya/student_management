package com.example.demo.model.attendance;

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
@Table(name = "semester_month_uploads", uniqueConstraints = @UniqueConstraint(
        name = "uk_semester_month_upload", columnNames = {"semester_id", "month_name"}))
public class SemesterMonthUpload {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Column(name = "month_name", nullable = false, length = 20)
    private String month;

    protected SemesterMonthUpload() {
    }

    public SemesterMonthUpload(Semester semester, String month) {
        this.semester = semester;
        this.month = month;
    }

    public String getMonth() {
        return month;
    }
}
