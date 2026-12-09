package com.example.demo.repository.student;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.student.Student;

public interface StudentRepository extends JpaRepository<Student,Integer> {
      List<Student> findByName(String name);
      List<Student> findByNameAndDepartment_Id(String name, Integer departmentId);
      boolean existsByNameIgnoreCase(String name);
      List<Student> findByNameContainingIgnoreCase(String name);
      List<Student> findByCgpaGreaterThan(Double cgpa);
      List<Student> findByEmailIgnoreCase(String email);
      boolean existsByEmailIgnoreCase(String email);
      
      @Query("select s from Student s where s.department.dep_name = :departmentName and s.cgpa = :cgpa")
       List<Student> findByDepartmentNameAndCgpa(
          @Param("departmentName") String departmentName,
          @Param("cgpa") Double cgpa);
      @Query("select s from Student s where s.cgpa>= :cgpa")
      List<Student> findStudentWithGreaterThancgpa(@Param("cgpa") Double cgpa);

      @Query("select s from Student s where lower(s.email)=lower(:email)")
      List<Student> findByEmailJpql(@Param("email") String email);
    
}
