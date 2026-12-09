package com.example.demo.controller.student;

import com.example.demo.dto.student.StudentRequest;
import com.example.demo.dto.student.StudentResponse;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.model.student.Student;
import com.example.demo.service.student.StudentService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/students")
@SecurityRequirement(name = "bearerAuth")
public class StudentController {

    private final StudentService service;
    private final StudentMapper mapper;

    public StudentController(StudentService service, StudentMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<StudentResponse> getStudents() {
        return service.getAllStudents()
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PostMapping 
    public StudentResponse addStudent(@Valid @RequestBody StudentRequest st){
        var savedStudent = service.addStudent(st.name(), st.departmentId(),st.cgpa(),st.email());
        return mapper.toResponse(savedStudent);
    }


    @GetMapping("/id/{id}")
    public StudentResponse getStudentbyId(@PathVariable int id) {
        return mapper.toResponse(service.getStudentbyID(id));
    }

    @GetMapping("/name")
    public List<StudentResponse> getStudentbyName(@RequestParam String name) {
        return service.getStudentbyName(name)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/search")
    public List<StudentResponse> searchStudentsByName(@RequestParam String name) {
        return service.getStudentbyNameIgnore(name)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/email")
    public List<StudentResponse> getStudentbyEmail(@RequestParam String email) {
        return service.findByEmail(email)
                .stream()
                .map(mapper::toResponse)
                .toList();
        }

    @GetMapping("/namendDep")
    public List<StudentResponse> getStudentbyNameandDep(
            @RequestParam String name,
            @RequestParam Integer departmentId) {
        return service.getStudentbyNameandDep(name, departmentId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @PutMapping("/id/{id}")
    public StudentResponse updateStudent(
            @PathVariable int id,
            @Valid @RequestBody StudentRequest request) {
        Student updatedStudent = service.updateStudent(
                id,
                request.name(),
                request.departmentId(),
                request.cgpa(),
                request.email()
        );
        return mapper.toResponse(updatedStudent);
    }

    @DeleteMapping("/id/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable int id) {
        service.deleteStudent(id);
    }
}
