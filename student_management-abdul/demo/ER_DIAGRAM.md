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
        INTEGER department_id FK
    }

    APP_USERS ||--o{ REFRESH_TOKENS : "issues"
    DEPARTMENT ||--o{ STUDENTS : "contains"
```
