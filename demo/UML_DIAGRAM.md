# UML Diagram

```mermaid
classDiagram
    direction LR

    class AuthController {
        -AuthService authService
        -long refreshTokenExpirationDays
        -boolean refreshCookieSecure
        +register(RegisterRequest) ResponseEntity~Void~
        +login(LoginRequest) ResponseEntity~TokenResponse~
        +refresh(String) ResponseEntity~TokenResponse~
    }

    class StudentController {
        -StudentService service
        -StudentMapper mapper
        +getStudents() List~StudentResponse~
        +addStudent(StudentRequest) StudentResponse
        +getStudentbyId(int) StudentResponse
        +getStudentbyName(String) List~StudentResponse~
        +searchStudentsByName(String) List~StudentResponse~
        +getStudentbyEmail(String) List~StudentResponse~
        +getStudentbyNameandDep(String, Integer) List~StudentResponse~
        +updateStudent(int, StudentRequest) StudentResponse
        +deleteStudent(int) void
    }

    class AuthService {
        +register(String, String) void
        +login(String, String) IssuedTokenPair
        +refresh(String) IssuedTokenPair
    }

    class StudentService {
        +getAllStudents() List~Student~
        +getStudentbyID(int) Student
        +getStudentbyName(String) List~Student~
        +getStudentbyNameIgnore(String) List~Student~
        +findByEmail(String) List~Student~
        +getStudentbyNameandDep(String, Integer) List~Student~
        +addStudent(String, Integer, Double, String, String) Student
        +updateStudent(int, String, Integer, Double, String, String) Student
        +deleteStudent(int) void
    }

    class JwtTokenService {
        +createTokenPair(Authentication, String) IssuedTokenPair
    }

    class RefreshTokenService {
        +create(AppUser) String
        +validateAndRotate(String) RefreshToken
        +sha256(String) String
    }

    class AppUserDetailsService

    class StudentMapper {
        +toResponse(Student) StudentResponse
    }

    class AppUser {
        -Long id
        -String username
        -String passwordHash
        -String role
        +getId() Long
        +getUsername() String
        +getPasswordHash() String
        +getRole() String
    }

    class Department {
        -Integer id
        -String dep_name
        +getDepartment() String
        +setName(String) void
    }

    class Student {
        -Integer id
        -String name
        -String email
        -Double cgpa
        -String registerNumber
        -List~StudentSemesterAttendance~ semesterAttendances
        +getId() Integer
        +getName() String
        +getEmail() String
        +getCgpa() Double
        +getDepartment() Department
        +getSemesterAttendance() Map~String, BigDecimal~
    }

    class StudentSemesterAttendance {
        -Integer id
        -BigDecimal percentage
        +addMonthlyPercentage(BigDecimal, int) void
    }

    class Semester {
        -Integer id
        -int semesterNumber
        -String academicYear
    }

    class RefreshToken {
        -Long id
        -String tokenHash
        -Instant expiresAt
        -boolean revoked
        +getAppUser() AppUser
        +isRevoked() boolean
        +revoke() void
    }

    class IssuedTokenPair {
        <<record>>
        +accessToken String
        +refreshToken String
        +tokenType String
        +accessTokenExpiresIn long
    }

    class StudentRequest {
        <<record>>
        +name String
        +registerNumber String
        +departmentId Integer
        +cgpa Double
        +email String
        +registerNumber String
        +semesterAttendance Map~String, BigDecimal~
    }

    class StudentResponse {
        <<record>>
        +id Integer
        +name String
        +department String
        +cgpa Double
        +email String
    }

    class RegisterRequest {
        <<record>>
        +username String
        +password String
    }

    class LoginRequest {
        <<record>>
        +username String
        +password String
    }

    class TokenResponse {
        <<record>>
        +accessToken String
        +tokenType String
        +accessTokenExpiresIn long
    }

    class StudentRepository
    class DepartmentRepository
    class AppUserRepository
    class RefreshTokenRepository

    AuthController --> AuthService
    AuthController ..> RegisterRequest
    AuthController ..> LoginRequest
    AuthController ..> TokenResponse
    AuthController ..> IssuedTokenPair

    StudentController --> StudentService
    StudentController --> StudentMapper
    StudentController ..> StudentRequest
    StudentController ..> StudentResponse

    AuthService --> AppUserRepository
    AuthService --> JwtTokenService
    AuthService --> RefreshTokenService
    AuthService ..> AppUser
    AuthService ..> RefreshToken

    RefreshTokenService --> RefreshTokenRepository
    RefreshTokenService ..> AppUser
    RefreshTokenService ..> RefreshToken

    StudentService --> StudentRepository
    StudentService --> DepartmentRepository
    StudentService ..> Student
    StudentService ..> Department

    StudentMapper ..> Student
    StudentMapper ..> StudentResponse

    RefreshToken "0..*" --> "1" AppUser : belongs to
    Student "0..*" --> "0..1" Department : belongs to
    Student "1" --> "0..*" StudentSemesterAttendance : has
    StudentSemesterAttendance "0..*" --> "1" Semester : tracks
```
