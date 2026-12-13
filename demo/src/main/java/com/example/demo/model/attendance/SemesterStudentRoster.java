package com.example.demo.model.attendance;

import com.example.demo.model.student.Student;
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
@Table(name = "semester_student_roster", uniqueConstraints = @UniqueConstraint(
        name = "uk_semester_roster_student", columnNames = {"semester_id", "student_id"}))
public class SemesterStudentRoster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    protected SemesterStudentRoster() {
    }

    public SemesterStudentRoster(Semester semester, Student student) {
        this.semester = semester;
        this.student = student;
    }

    public Integer getStudentId() {
        return student.getId();
    }
}
