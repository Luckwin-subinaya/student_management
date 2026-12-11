package com.example.demo.model.student;

import jakarta.persistence.Column;

import com.example.demo.model.department.Department;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="students")
@org.hibernate.annotations.DynamicUpdate // only changed columns are written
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
}
