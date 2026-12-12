package com.example.demo.service.attendance;

import com.example.demo.dto.attendance.AttendanceSummaryResponse;
import com.example.demo.dto.attendance.AttendanceUploadResponse;
import com.example.demo.dto.attendance.SemesterResponse;
import com.example.demo.exception.AttendanceException;
import com.example.demo.model.attendance.Semester;
import com.example.demo.model.student.Student;
import com.example.demo.repository.attendance.SemesterRepository;
import com.example.demo.repository.student.StudentRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Month;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AttendanceCsvService {

    private record Row(Student student, BigDecimal percentage) {
    }

    private final SemesterRepository semesters;
    private final StudentRepository students;
    private final SemesterService semesterService;

    public AttendanceCsvService(SemesterRepository semesters,
                                StudentRepository students, SemesterService semesterService) {
        this.semesters = semesters;
        this.students = students;
        this.semesterService = semesterService;
    }

    @Transactional
    public AttendanceUploadResponse upload(
            Integer semesterId, String monthName, MultipartFile file, String username) {
        Semester semester = semesters.findByIdForUpdate(semesterId).orElseThrow(() ->
                new AttendanceException(HttpStatus.NOT_FOUND, "Semester not found"));
        semesterService.checkOwnDepartment(semester.getDepartment().getId(), username);

        String month = parseMonth(monthName);
        if (semester.getStatus() == Semester.Status.COMPLETED) {
            throw new AttendanceException(HttpStatus.CONFLICT, "Semester is already completed");
        }
        if (semester.months().contains(month)) {
            throw new AttendanceException(HttpStatus.CONFLICT,
                    month + " is already uploaded. Replacement is not supported.");
        }

        // Validate the whole file first. Nothing is changed unless every row is valid.
        List<Row> rows = parse(file, semester);
        List<Integer> ids = rows.stream().map(r -> r.student().getId()).toList();

        // Import policy: the first month fixes the roster; later months must match it.
        List<Integer> roster = semester.rosterIds();
        if (!roster.isEmpty() && (ids.size() != roster.size() || !ids.containsAll(roster))) {
            throw invalid("CSV must contain exactly the same " + roster.size()
                    + " students as the first upload");
        }
        for (Row row : rows) {
            var attendance =
                    row.student().getAttendanceForSemester(semester.getId());
            boolean alreadyHasAttendance =
                    attendance != null && attendance.getPercentage() != null;
            if (roster.isEmpty() && alreadyHasAttendance) {
                throw invalid(row.student().getRegisterNumber()
                        + " already has attendance for semester "
                        + semester.getSemesterNumber());
            } else if (!roster.isEmpty() && !alreadyHasAttendance) {
                throw invalid(row.student().getRegisterNumber()
                        + " is missing previously uploaded attendance for this semester");
            }
        }

        int previousMonths = semester.months().size();
        rows.forEach(row -> row.student().recordMonthlyAttendance(
                semester, row.percentage(), previousMonths));
        semester.recordUpload(month, ids);

        return new AttendanceUploadResponse(SemesterResponse.from(semester),
                rows.stream().map(r -> AttendanceSummaryResponse.from(r.student())).toList());
    }

    private String parseMonth(String value) {
        try {
            return Month.valueOf(value.trim().toUpperCase(Locale.ROOT)).name();
        } catch (IllegalArgumentException e) {
            throw invalid("Invalid month: " + value);
        }
    }

    private List<Row> parse(MultipartFile file, Semester semester) {
        List<String> lines;
        try {
            lines = new String(file.getBytes(), StandardCharsets.UTF_8)
                    .replace("\uFEFF", "").lines().toList();
        } catch (IOException e) {
            throw invalid("Could not read the file");
        }
        if (lines.isEmpty() || !String.join(",", cells(lines.get(0)))
                .equalsIgnoreCase("student_id,number_of_days,present_days")) {
            throw invalid("Header must be: student_id,number_of_days,present_days");
        }

        Map<Integer, Row> rows = new LinkedHashMap<>();
        List<String> errors = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).isBlank()) {
                continue;
            }
            String at = "Line " + (i + 1) + ": ";
            String[] c = cells(lines.get(i));
            if (c.length != 3) {
                errors.add(at + "expected 3 columns");
                continue;
            }
            int working;
            int present;
            try {
                working = Integer.parseInt(c[1]);
                present = Integer.parseInt(c[2]);
            } catch (NumberFormatException e) {
                errors.add(at + "days must be whole numbers");
                continue;
            }
            if (working < 1 || working > 31 || present < 0 || present > working) {
                errors.add(at + "need 1<=number_of_days<=31 and 0<=present_days<=number_of_days");
                continue;
            }
            Student student = students.findByRegisterNumberIgnoreCase(c[0]).orElse(null);
            if (student == null) {
                errors.add(at + "no student with register number " + c[0]);
            } else if (student.getDepartment() == null || !Objects.equals(
                    student.getDepartment().getId(), semester.getDepartment().getId())) {
                errors.add(at + c[0] + " is not in this department");
            } else {
                BigDecimal percentage = BigDecimal.valueOf(present)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(working), 8, RoundingMode.HALF_UP);
                if (rows.put(student.getId(), new Row(student, percentage)) != null) {
                    errors.add(at + "duplicate row for " + c[0]);
                }
            }
        }
        if (!errors.isEmpty()) {
            throw invalid(String.join("; ", errors.subList(0, Math.min(10, errors.size()))));
        }
        if (rows.isEmpty()) {
            throw invalid("CSV has no student rows");
        }
        return new ArrayList<>(rows.values());
    }

    private static String[] cells(String line) {
        String[] parts = line.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim().replaceAll("^\"|\"$", "");
        }
        return parts;
    }

    private static AttendanceException invalid(String message) {
        return new AttendanceException(HttpStatus.BAD_REQUEST, message);
    }
}