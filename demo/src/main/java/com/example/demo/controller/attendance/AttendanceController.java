package com.example.demo.controller.attendance;

import com.example.demo.dto.attendance.AttendanceSummaryResponse;
import com.example.demo.dto.attendance.SemesterResponse;
import com.example.demo.dto.attendance.StudentSemesterAttendanceReport;
import com.example.demo.exception.AttendanceException;
import com.example.demo.model.attendance.Semester;
import com.example.demo.model.student.Student;
import com.example.demo.model.student.StudentMonthlyAttendance;
import com.example.demo.repository.attendance.AttendanceColumns;
import com.example.demo.repository.attendance.SemesterRepository;
import com.example.demo.repository.attendance.StudentMonthlyAttendanceRepository;
import com.example.demo.repository.student.StudentRepository;
import com.example.demo.service.attendance.SemesterService;
import com.example.demo.service.student.StudentService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/attendance")
@SecurityRequirement(name = "bearerAuth")
public class AttendanceController {

    private final StudentService studentService;
    private final SemesterService semesterService;
    private final StudentRepository students;
    private final AttendanceColumns columns;
    private final SemesterRepository semesters;
    private final StudentMonthlyAttendanceRepository monthlyAttendance;

    public AttendanceController(StudentService studentService,
            SemesterService semesterService, StudentRepository students,
            AttendanceColumns columns, SemesterRepository semesters,
            StudentMonthlyAttendanceRepository monthlyAttendance) {
        this.studentService = studentService;
        this.semesterService = semesterService;
        this.students = students;
        this.columns = columns;
        this.semesters = semesters;
        this.monthlyAttendance = monthlyAttendance;
    }

    @GetMapping("/me")
    public AttendanceSummaryResponse myAttendance(Principal p) {
        return summary(studentService.getOwnStudent(p.getName()));
    }

    @GetMapping("/me/semesters")
    public List<SemesterResponse> mySemesters(Principal p) {
        Student student = studentService.getOwnStudent(p.getName());
        return semesters.findByDepartment_IdOrderByAcademicYearDescSemesterNumberAsc(
                        student.getDepartment().getId())
                .stream()
                .filter(semester -> semester.months().size() > 0
                        && semester.rosterIds().contains(student.getId())
                        && (monthlyAttendance.existsByStudent_IdAndSemester_Id(
                                        student.getId(), semester.getId())
                                || columns.get(
                                        semester.getSemesterNumber(), student.getId()) != null))
                .map(SemesterResponse::from)
                .toList();
    }

    @GetMapping("/me/semester/{semesterId}")
    public StudentSemesterAttendanceReport mySemesterAttendance(
            @PathVariable Integer semesterId, Principal p) {
        Student student = studentService.getOwnStudent(p.getName());
        Semester semester = semesters.findById(semesterId).orElseThrow(() ->
                new AttendanceException(HttpStatus.NOT_FOUND, "Semester not found"));
        if (!semester.getDepartment().getId().equals(student.getDepartment().getId())
                || !semester.rosterIds().contains(student.getId())) {
            throw new AttendanceException(
                    HttpStatus.NOT_FOUND, "Attendance report not found");
        }

        var monthlyRows = monthlyAttendance.findByStudent_IdAndSemester_IdOrderByIdAsc(
                student.getId(), semesterId);
        BigDecimal percentage = null;
        if (semester.getStatus() == Semester.Status.COMPLETED) {
            percentage = monthlyRows.isEmpty()
                    ? columns.get(semester.getSemesterNumber(), student.getId())
                    : cumulativePercentage(monthlyRows);
        }
        if (percentage == null && monthlyRows.isEmpty()) {
            throw new AttendanceException(HttpStatus.NOT_FOUND, "Attendance report not found");
        }
        int cumulativeWorking = 0;
        int cumulativePresent = 0;
        List<StudentSemesterAttendanceReport.MonthlyCumulativeAttendance> monthly =
                new ArrayList<>();
        for (var row : monthlyRows) {
            cumulativeWorking += row.getWorkingDays();
            cumulativePresent += row.getPresentDays();
            monthly.add(new StudentSemesterAttendanceReport.MonthlyCumulativeAttendance(
                    row.getMonth(), percentage(cumulativeWorking, cumulativePresent)));
        }

        return new StudentSemesterAttendanceReport(
                semester.getId(), semester.getSemesterNumber(),
                semester.getAcademicYear(), percentage, monthly);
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
        if (student.getDepartment() == null) {
            return AttendanceSummaryResponse.from(student, columns.read(student.getId()));
        }
        Set<Integer> inProgressSemesters = semesters
                .findByDepartment_IdOrderByAcademicYearDescSemesterNumberAsc(
                        student.getDepartment().getId())
                .stream()
                .filter(semester -> semester.getStatus() == Semester.Status.IN_PROGRESS)
                .map(Semester::getSemesterNumber)
                .collect(Collectors.toSet());
        return AttendanceSummaryResponse.from(
                student, inProgressSemesters.isEmpty()
                        ? columns.read(student.getId())
                        : columns.read(student.getId(), inProgressSemesters));
    }

    private static BigDecimal cumulativePercentage(List<StudentMonthlyAttendance> rows) {
        int workingDays = rows.stream()
                .mapToInt(StudentMonthlyAttendance::getWorkingDays)
                .sum();
        int presentDays = rows.stream()
                .mapToInt(StudentMonthlyAttendance::getPresentDays)
                .sum();
        return percentage(workingDays, presentDays);
    }

    private static BigDecimal percentage(int workingDays, int presentDays) {
        return BigDecimal.valueOf(presentDays * 100L)
                .divide(BigDecimal.valueOf(workingDays), 2, RoundingMode.HALF_UP);
    }
}
