package com.example.demo.service.student;

import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.repository.student.StudentRepository;

import org.springframework.stereotype.Service;
import com.example.demo.exception.*;

import java.util.List;

@Service 
public class StudentService {

    private final StudentRepository repository;
    private final DepartmentRepository departmentRepository;

    public StudentService(StudentRepository repository, DepartmentRepository departmentRepository){
          this.repository=repository;
          this.departmentRepository = departmentRepository;
    }

    public List<Student> getAllStudents(){
        return repository.findAll();
    }

    public Student getStudentbyID(int id){
        return repository.findById(id).orElseThrow(
            ()-> new StudentNotFoundException("Student not found with id " + id));

}
   public List<Student> getStudentbyName(String name){
    return repository.findByName(name);
   }

   public List<Student> getStudentbyNameIgnore(String name){
    return repository.findByNameContainingIgnoreCase(name);
   }

   public List<Student> findByEmail(String email){
    return repository.findByEmailIgnoreCase(email);
   }
   public List<Student> findCgpaGreater(double cgpa){
    return repository.findByCgpaGreaterThan(cgpa);
   }
   public List<Student> findbyDepAndCgpa(String dep_name, double cgpa){
    return repository.findByDepartmentNameAndCgpa(dep_name,cgpa);
   }


   public List<Student> getStudentbyNameandDep(String name, Integer departmentId){
    return repository.findByNameAndDepartment_Id(name, departmentId);
   }

   public Student addStudent(String name, Integer departmentId, Double cgpa, String email) {
    String normalizedName = name.trim();
    String normalizedEmail = email.trim();

    if (repository.existsByNameIgnoreCase(normalizedName)) {
        throw new StudentAlreadyExistsException(
                "A student with this name already exists"
        );
    }

    if (repository.existsByEmailIgnoreCase(normalizedEmail)) {
        throw new StudentAlreadyExistsException(
                "A student with this email already exists"
        );
    }

    Department department = departmentRepository.findById(departmentId)
            .orElseThrow(() -> new DepartmentNotFoundException(
                    "Department not found with id " + departmentId
            ));

    Student student = new Student(null, normalizedName, department, cgpa, normalizedEmail);
    return repository.save(student);
   }

   public Student updateStudent(
        int id, String name, Integer departmentId, Double cgpa, String email) {
    Student student = getStudentbyID(id);

    Department department = departmentRepository.findById(departmentId)
            .orElseThrow(() -> new DepartmentNotFoundException(
                    "Department not found with id " + departmentId
            ));

    student.setName(name);
    student.setDepartment(department);
    student.setCgpa(cgpa);
    student.setEmail(email);

    return repository.save(student);
}

public void deleteStudent(int id) {
    Student student = getStudentbyID(id);
    repository.delete(student);
}
}
