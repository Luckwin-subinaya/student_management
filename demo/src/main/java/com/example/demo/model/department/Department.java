
package com.example.demo.model.department;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String dep_name;

    public Department() {
    }

    public Department(String name) {
        this.dep_name = name;
    }

    public Integer getId() {
        return id;
    }

    public String getDepartment() {
        return dep_name;
    }

    public void setName(String name) {
        this.dep_name = name;
    }
}
