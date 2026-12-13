# Entity-Relationship Diagram

```mermaid
erDiagram
    APP_USERS {
        BIGINT id PK
        VARCHAR_80 username UK "not null"
        VARCHAR_100 password_hash "not null"
        VARCHAR_20 role "not null"
    }

    REFRESH_TOKENS {
        BIGINT id PK
        VARCHAR_64 token_hash UK "not null"
        BIGINT app_user_id FK "not null"
        TIMESTAMP expires_at "not null"
        BOOLEAN revoked "not null"
    }

    DEPARTMENT {
        INTEGER id PK
        VARCHAR dep_name
    }

    STUDENTS {
        INTEGER id PK
        VARCHAR name
        VARCHAR email
        DOUBLE cgpa
        VARCHAR register_number UK
        INTEGER department_id FK
    }

    SEMESTERS {
        INTEGER id PK
        INTEGER semester_number
        VARCHAR academic_year
        INTEGER department_id FK
    }

    STUDENT_SEMESTER_ATTENDANCE {
        INTEGER id PK
        INTEGER student_id FK
        INTEGER semester_id FK
        DECIMAL percentage
        "UNIQUE student_id, semester_id"
    }

    STUDENT_MONTHLY_ATTENDANCE {
        INTEGER id PK
        INTEGER student_id FK
        INTEGER semester_id FK
        VARCHAR month_name
        INTEGER working_days
        INTEGER present_days
        INTEGER cumulative_working_days
        INTEGER cumulative_present_days
        DECIMAL cumulative_percentage
        "UNIQUE student_id, semester_id, month_name"
    }

    APP_USERS ||--o{ REFRESH_TOKENS : "issues"
    DEPARTMENT ||--o{ STUDENTS : "contains"
    DEPARTMENT ||--o{ SEMESTERS : "configures"
    STUDENTS ||--o{ STUDENT_SEMESTER_ATTENDANCE : "has percentages"
    SEMESTERS ||--o{ STUDENT_SEMESTER_ATTENDANCE : "tracks"
    STUDENTS ||--o{ STUDENT_MONTHLY_ATTENDANCE : "has monthly totals"
    SEMESTERS ||--o{ STUDENT_MONTHLY_ATTENDANCE : "tracks cumulative months"
```

Semester percentages remain available as summaries. Each new CSV upload also
stores its monthly present/working-day totals and cumulative percentage for
student report charts. Older uploads are not backfilled, so only their existing
semester summary is available.
