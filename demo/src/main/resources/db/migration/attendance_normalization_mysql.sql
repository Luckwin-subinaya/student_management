-- Run against a backed-up MySQL database before deploying the normalized entities.
-- Preflight: inspect roster IDs that do not reference an existing student before migration.
-- Keep semesters.uploaded_months and semesters.roster until the backfill is verified.

SELECT s.id AS semester_id, roster_values.student_id AS missing_student_id
FROM semesters s
JOIN JSON_TABLE(
    CONCAT('["', REPLACE(s.roster, ',', '","'), '"]'),
    '$[*]' COLUMNS (student_id INT PATH '$')
) AS roster_values
LEFT JOIN students st ON st.id = roster_values.student_id
WHERE s.roster IS NOT NULL
  AND TRIM(s.roster) <> ''
  AND st.id IS NULL;

CREATE TABLE IF NOT EXISTS semester_month_uploads (
    id INT NOT NULL AUTO_INCREMENT,
    semester_id INT NOT NULL,
    month_name VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_semester_month_upload UNIQUE (semester_id, month_name),
    CONSTRAINT fk_month_upload_semester
        FOREIGN KEY (semester_id) REFERENCES semesters (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS semester_student_roster (
    id INT NOT NULL AUTO_INCREMENT,
    semester_id INT NOT NULL,
    student_id INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_semester_roster_student UNIQUE (semester_id, student_id),
    CONSTRAINT fk_semester_roster_semester
        FOREIGN KEY (semester_id) REFERENCES semesters (id),
    CONSTRAINT fk_semester_roster_student
        FOREIGN KEY (student_id) REFERENCES students (id)
) ENGINE=InnoDB;

INSERT IGNORE INTO semester_month_uploads (semester_id, month_name)
SELECT s.id, month_values.month_name
FROM semesters s
JOIN JSON_TABLE(
    CONCAT('["', REPLACE(s.uploaded_months, ',', '","'), '"]'),
    '$[*]' COLUMNS (month_name VARCHAR(20) PATH '$')
) AS month_values
WHERE s.uploaded_months IS NOT NULL
  AND TRIM(s.uploaded_months) <> '';

INSERT IGNORE INTO semester_student_roster (semester_id, student_id)
SELECT s.id, roster_values.student_id
FROM semesters s
JOIN JSON_TABLE(
    CONCAT('["', REPLACE(s.roster, ',', '","'), '"]'),
    '$[*]' COLUMNS (student_id INT PATH '$')
) AS roster_values
WHERE s.roster IS NOT NULL
  AND TRIM(s.roster) <> '';

-- Compare source-token and migrated-row counts before running the cleanup script.
SELECT s.id AS semester_id,
       IF(TRIM(COALESCE(s.uploaded_months, '')) = '', 0,
          1 + LENGTH(s.uploaded_months) - LENGTH(REPLACE(s.uploaded_months, ',', '')))
           AS source_month_count,
       (SELECT COUNT(*) FROM semester_month_uploads u WHERE u.semester_id = s.id)
           AS migrated_month_count,
       IF(TRIM(COALESCE(s.roster, '')) = '', 0,
          1 + LENGTH(s.roster) - LENGTH(REPLACE(s.roster, ',', '')))
           AS source_roster_count,
       (SELECT COUNT(*) FROM semester_student_roster r WHERE r.semester_id = s.id)
           AS migrated_roster_count
FROM semesters s;

-- Check that stored cumulative values match what the monthly records now produce.
WITH expected AS (
    SELECT id,
           SUM(working_days) OVER (
               PARTITION BY student_id, semester_id ORDER BY id
           ) AS cumulative_working_days,
           SUM(present_days) OVER (
               PARTITION BY student_id, semester_id ORDER BY id
           ) AS cumulative_present_days,
           ROUND(
               100 * SUM(present_days) OVER (
                   PARTITION BY student_id, semester_id ORDER BY id
               ) / SUM(working_days) OVER (
                   PARTITION BY student_id, semester_id ORDER BY id
               ),
               2
           ) AS cumulative_percentage
    FROM student_monthly_attendance
)
SELECT a.id,
       a.cumulative_working_days AS stored_working,
       e.cumulative_working_days AS calculated_working,
       a.cumulative_present_days AS stored_present,
       e.cumulative_present_days AS calculated_present,
       a.cumulative_percentage AS stored_percentage,
       e.cumulative_percentage AS calculated_percentage
FROM student_monthly_attendance a
JOIN expected e ON e.id = a.id
WHERE a.cumulative_working_days <> e.cumulative_working_days
   OR a.cumulative_present_days <> e.cumulative_present_days
   OR a.cumulative_percentage <> e.cumulative_percentage;
