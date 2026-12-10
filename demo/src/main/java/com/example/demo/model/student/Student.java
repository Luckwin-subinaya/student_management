package com.example.demo.model.student;

import com.example.demo.model.department.Department;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;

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

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem1_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem1_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem1_percentage", precision = 5, scale = 2))
    private SemesterStats sem1;

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem2_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem2_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem2_percentage", precision = 5, scale = 2))
    private SemesterStats sem2;

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem3_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem3_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem3_percentage", precision = 5, scale = 2))
    private SemesterStats sem3;

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem4_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem4_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem4_percentage", precision = 5, scale = 2))
    private SemesterStats sem4;

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem5_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem5_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem5_percentage", precision = 5, scale = 2))
    private SemesterStats sem5;

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem6_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem6_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem6_percentage", precision = 5, scale = 2))
    private SemesterStats sem6;

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem7_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem7_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem7_percentage", precision = 5, scale = 2))
    private SemesterStats sem7;

    @Embedded
    @AttributeOverride(name = "presentDays", column = @Column(name = "sem8_present_days"))
    @AttributeOverride(name = "workingDays", column = @Column(name = "sem8_working_days"))
    @AttributeOverride(name = "percentage", column = @Column(name = "sem8_percentage", precision = 5, scale = 2))
    private SemesterStats sem8;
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

    public SemesterStats getSemester(int number) {
        return switch (number) {
            case 1 -> sem1;
            case 2 -> sem2;
            case 3 -> sem3;
            case 4 -> sem4;
            case 5 -> sem5;
            case 6 -> sem6;
            case 7 -> sem7;
            case 8 -> sem8;
            default -> throw new IllegalArgumentException("Semester must be 1 to 8");
        };
    }

    public void addAttendance(int number, int present, int working) {
        SemesterStats stats = getSemester(number);
        if (stats == null) {
            stats = new SemesterStats();
            switch (number) {
                case 1 -> sem1 = stats;
                case 2 -> sem2 = stats;
                case 3 -> sem3 = stats;
                case 4 -> sem4 = stats;
                case 5 -> sem5 = stats;
                case 6 -> sem6 = stats;
                case 7 -> sem7 = stats;
                case 8 -> sem8 = stats;
                default -> throw new IllegalArgumentException("Semester must be 1 to 8");
            }
        }
        stats.add(present, working);
    }

    public java.util.Map<String, java.math.BigDecimal> getSemesterAttendance() {
        var result = new java.util.LinkedHashMap<String, java.math.BigDecimal>();
        for (int i = 1; i <= 8; i++) {
            SemesterStats stats = getSemester(i);
            result.put("sem" + i, stats == null ? null : stats.getPercentage());
        }
        return result;
    }



    
}
