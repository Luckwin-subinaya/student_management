package com.example.demo.repository.attendance;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** The sem{N}_percentage columns of the students table, created only when needed. */
@Repository
public class AttendanceColumns {

    private final JdbcTemplate jdbc;

    public AttendanceColumns(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static String column(int semester) {
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be 1 to 8");
        }
        return "sem" + semester + "_percentage";
    }

    private boolean exists(int semester) {
        Integer count = jdbc.queryForObject(
                "select count(*) from information_schema.columns where table_schema = database() "
                        + "and table_name = 'students' and column_name = ?",
                Integer.class, column(semester));
        return count != null && count > 0;
    }

    /** Adds the column if missing. Call outside a transaction (MySQL DDL auto-commits). */
    public void create(int semester) {
        if (!exists(semester)) {
            jdbc.execute("alter table students add column " + column(semester) + " decimal(5,2) null");
        }
    }

    public BigDecimal get(int semester, Integer studentId) {
        return jdbc.queryForObject("select " + column(semester) + " from students where id = ?",
                BigDecimal.class, studentId);
    }

    public void set(int semester, Integer studentId, BigDecimal percentage) {
        jdbc.update("update students set " + column(semester) + " = ? where id = ?",
                percentage, studentId);
    }

    /** Only semesters that have a value, e.g. {"sem1": 86.00}. */
    public Map<String, BigDecimal> read(Integer studentId) {
        return read(studentId, Set.of());
    }

    /** Excludes values that belong to semesters whose attendance is still being uploaded. */
    public Map<String, BigDecimal> read(Integer studentId, Set<Integer> excludedSemesters) {
        List<Integer> semesters = new ArrayList<>();
        for (int n = 1; n <= 8; n++) {
            if (exists(n) && !excludedSemesters.contains(n)) {
                semesters.add(n);
            }
        }
        Map<String, BigDecimal> result = new LinkedHashMap<>();
        for (int n : semesters) {
            BigDecimal value = get(n, studentId);
            if (value != null) {
                result.put("sem" + n, value);
            }
        }
        return result;
    }
}
