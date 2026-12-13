package com.example.demo.service.attendance;

import com.example.demo.dto.attendance.AttendanceSummaryResponse;
import com.example.demo.dto.attendance.AttendanceUploadResponse;
import com.example.demo.dto.attendance.SemesterResponse;
import com.example.demo.exception.AttendanceException;
import com.example.demo.model.attendance.Semester;
import com.example.demo.model.student.Student;
import com.example.demo.model.student.StudentMonthlyAttendance;
import com.example.demo.repository.attendance.AttendanceColumns;
import com.example.demo.repository.attendance.SemesterRepository;
import com.example.demo.repository.attendance.StudentMonthlyAttendanceRepository;
import com.example.demo.repository.student.StudentRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.Month;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AttendanceCsvService {

    private record Row(Student student, int working, int present) {
    }

    private final SemesterRepository semesters;
    private final StudentRepository students;
    private final SemesterService semesterService;
    private final AttendanceColumns columns;
    private final StudentMonthlyAttendanceRepository monthlyAttendance;

    public AttendanceCsvService(SemesterRepository semesters,
            StudentRepository students, SemesterService semesterService,
            AttendanceColumns columns,
            StudentMonthlyAttendanceRepository monthlyAttendance) {
        this.semesters = semesters;
        this.students = students;
        this.semesterService = semesterService;
        this.columns = columns;
        this.monthlyAttendance = monthlyAttendance;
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
        List<Integer> roster = students.findAllById(semester.rosterIds())
                .stream().map(Student::getId).toList(); // ignores deleted students
        boolean first = semester.rosterIds().isEmpty();
        if (!first && (ids.size() != roster.size() || !ids.containsAll(roster))) {
            throw invalid("CSV must contain exactly the same " + roster.size()
                    + " students as the first upload");
        }

        int working = rows.get(0).working();
        if (rows.stream().anyMatch(r -> r.working() != working)) {
            throw invalid("number_of_days must be the same for every student in a month");
        }

        int number = semester.getSemesterNumber();
        int oldTotal = semester.totalWorkingDays();
        Map<Integer, BigDecimal> results = new LinkedHashMap<>();
        Map<Integer, int[]> previousTotals = new HashMap<>();
        for (StudentMonthlyAttendance previous : monthlyAttendance
                .findBySemester_IdAndStudent_IdInOrderByIdAsc(semesterId, ids)) {
            int[] totals = previousTotals.computeIfAbsent(
                    previous.getStudentId(), ignored -> new int[2]);
            totals[0] += previous.getWorkingDays();
            totals[1] += previous.getPresentDays();
        }
        List<StudentMonthlyAttendance> monthlyRows = new ArrayList<>();
        for (Row row : rows) {
            BigDecimal old = columns.get(number, row.student().getId());
            int[] previous = previousTotals.get(row.student().getId());
            if (first && old != null) {
                throw invalid(row.student().getRegisterNumber()
                        + " already has attendance for semester " + number);
            }
            if (!first && old == null && previous == null) {
                throw invalid("Missing earlier percentage for " + row.student().getRegisterNumber());
            }
            int previousWorking = previous == null ? oldTotal : previous[0];
            int previousPresent = previous == null
                    ? first ? 0 : old.multiply(BigDecimal.valueOf(oldTotal))
                            .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP)
                            .intValueExact()
                    : previous[1];
            int cumulativeWorking = previousWorking + working;
            int cumulativePresent = previousPresent + row.present();
            BigDecimal percentage = BigDecimal.valueOf(cumulativePresent * 100L)
                    .divide(BigDecimal.valueOf(cumulativeWorking), 2, RoundingMode.HALF_UP);
            results.put(row.student().getId(), percentage);
            monthlyRows.add(new StudentMonthlyAttendance(row.student(), semester, month,
                    working, row.present()));
        }

        monthlyAttendance.saveAll(monthlyRows);
        semester.addWorkingDays(working);
        semester.recordUpload(month, rows.stream().map(Row::student).toList());
        if (semester.getStatus() == Semester.Status.COMPLETED) {
            results.forEach((id, percentage) -> columns.set(number, id, percentage));
        }

        return new AttendanceUploadResponse(SemesterResponse.from(semester),
                rows.stream().map(r -> AttendanceSummaryResponse.from(
                        r.student(), semester.getStatus() == Semester.Status.COMPLETED
                                ? columns.read(r.student().getId())
                                : columns.read(r.student().getId(), Set.of(number)))).toList());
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
            } else if (rows.put(student.getId(), new Row(student, working, present)) != null) {
                errors.add(at + "duplicate row for " + c[0]);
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
