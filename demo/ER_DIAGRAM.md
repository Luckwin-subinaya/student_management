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

    APP_USERS ||--o{ REFRESH_TOKENS : "issues"
    DEPARTMENT ||--o{ STUDENTS : "contains"
    DEPARTMENT ||--o{ SEMESTERS : "configures"
    STUDENTS ||--o{ STUDENT_SEMESTER_ATTENDANCE : "has percentages"
    SEMESTERS ||--o{ STUDENT_SEMESTER_ATTENDANCE : "tracks"
```

Attendance percentages are stored per student and configured semester. Monthly
percentages are averaged as uploads arrive; present-day and working-day totals
are used only while processing each CSV and are not persisted.
