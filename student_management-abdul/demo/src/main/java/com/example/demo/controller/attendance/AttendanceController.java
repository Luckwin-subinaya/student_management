package com.example.demo.controller.attendance;

import com.example.demo.dto.attendance.AttendanceSummaryResponse;
import com.example.demo.model.student.Student;
import com.example.demo.repository.attendance.AttendanceColumns;
import com.example.demo.repository.student.StudentRepository;
import com.example.demo.service.attendance.SemesterService;
import com.example.demo.service.student.StudentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.security.Principal;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendance")
@SecurityRequirement(name = "bearerAuth")
public class AttendanceController {

    private final StudentService studentService;
    private final SemesterService semesterService;
    private final StudentRepository students;
    private final AttendanceColumns columns;

    public AttendanceController(StudentService studentService,
            SemesterService semesterService, StudentRepository students,
            AttendanceColumns columns) {
        this.studentService = studentService;
        this.semesterService = semesterService;
        this.students = students;
        this.columns = columns;
    }

    @GetMapping("/students")
    public List<AttendanceSummaryResponse> all(Principal p) {
        return studentService.getAllStudents(p.getName())
                .stream().map(this::summary).toList();
    }

    @GetMapping("/students/{studentId}")
    public AttendanceSummaryResponse one(@PathVariable int studentId, Principal p) {
        return summary(
                studentService.getStudentbyID(studentId, p.getName()));
    }

    @GetMapping("/department/{departmentId}")
    public List<AttendanceSummaryResponse> byDepartment(
            @PathVariable Integer departmentId, Principal p) {
        semesterService.checkOwnDepartment(departmentId, p.getName());
        return all(p);
    }

    /** Students on the roster of one semester. */
    @GetMapping("/semester/{semesterId}")
    public List<AttendanceSummaryResponse> bySemester(
            @PathVariable Integer semesterId, Principal p) {
        var ids = semesterService.get(semesterId, p.getName()).rosterIds();
        return students.findAllById(ids).stream()
                .map(this::summary).toList();
    }

    private AttendanceSummaryResponse summary(Student student) {
        return AttendanceSummaryResponse.from(student, columns.read(student.getId()));
    }
}
