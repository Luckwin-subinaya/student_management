-- Run only after attendance_normalization_mysql.sql has been applied and verified.
-- Run only when the migration row counts match and the cumulative check returns no rows.
ALTER TABLE semesters
    DROP COLUMN uploaded_months,
    DROP COLUMN roster;

ALTER TABLE student_monthly_attendance
    DROP COLUMN cumulative_working_days,
    DROP COLUMN cumulative_present_days,
    DROP COLUMN cumulative_percentage;
