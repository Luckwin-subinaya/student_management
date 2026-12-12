package com.example.demo.model.student;

import com.example.demo.model.department.Department;
import com.example.demo.model.attendance.Semester;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Entity 
@Table(name="students")
@org.hibernate.annotations.DynamicUpdate
public class Student {

    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    private Integer id;
    private String name;
    private String email;
    private Double cgpa;

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;
    @Column(unique = true, length = 30)
    private String registerNumber;

    @OneToMany(
            mappedBy = "student",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.EAGER)
    private List<StudentSemesterAttendance> semesterAttendances = new ArrayList<>();
    public Student(){

    }

    public Student(Integer id, String name, Department department, Double cgpa, String email){
            this.id=id;
            this.name=name;
            this.department=department;
            this.cgpa=cgpa;
            this.email=email;
    }
    public String getName(){
         return name;
    }
    public Integer getId(){
        return id;
    }
    public Department getDepartment(){
        return department;
    } 

    public void setId(Integer id){
        this.id=id;
    }
    public void setName(String name){
        this.name=name;
    }
    public void setDepartment(Department department){
        this.department=department;
    }
    public void setEmail(String email){
        this.email=email;
    }
    public String getEmail(){
        return email;
    }
     public void setCgpa(Double cgpa){
        this.cgpa=cgpa;
    }
    public Double getCgpa(){
        return cgpa;
    }

    public String getRegisterNumber() {
        return registerNumber;
    }

    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    public StudentSemesterAttendance getAttendanceForSemester(Integer semesterId) {
        return semesterAttendances.stream()
                .filter(attendance -> Objects.equals(
                        attendance.getSemester().getId(), semesterId))
                .findFirst()
                .orElse(null);
    }

    public void initializeSemesterAttendance(Semester semester) {
        if (getAttendanceForSemester(semester.getId()) == null) {
            semesterAttendances.add(new StudentSemesterAttendance(this, semester, null));
        }
    }

    public void recordMonthlyAttendance(
            Semester semester, BigDecimal monthlyPercentage, int previousMonths) {
        StudentSemesterAttendance attendance = getAttendanceForSemester(semester.getId());
        if (attendance == null) {
            if (previousMonths != 0) {
                throw new IllegalStateException(
                        "Attendance percentage is missing for a previously uploaded semester");
            }
            attendance = new StudentSemesterAttendance(this, semester, monthlyPercentage);
            semesterAttendances.add(attendance);
        } else {
            attendance.addMonthlyPercentage(monthlyPercentage, previousMonths);
        }
    }

    public Map<String, BigDecimal> getSemesterAttendance() {
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        semesterAttendances.stream()
                .sorted(Comparator
                        .comparing((StudentSemesterAttendance attendance) ->
                                attendance.getSemester().getAcademicYear())
                        .thenComparingInt(attendance ->
                                attendance.getSemester().getSemesterNumber()))
                .forEach(attendance -> result.put(
                        "Semester " + attendance.getSemester().getSemesterNumber()
                                + " (" + attendance.getSemester().getAcademicYear() + ")",
                        attendance.getPercentage()));
        return result;
    }
}
