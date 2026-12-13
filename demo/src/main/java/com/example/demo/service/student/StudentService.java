package com.example.demo.service.student;

import com.example.demo.exception.DepartmentNotFoundException;
import com.example.demo.exception.PasswordTooLongException;
import com.example.demo.exception.StudentAlreadyExistsException;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.exception.UsernameAlreadyExistsException;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.auth.RefreshTokenRepository;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.repository.enrollment.CourseEnrollmentRepository;
import com.example.demo.repository.student.StudentRepository;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentService {

    private static final String USER_ROLE = "USER";
    private static final String DEPARTMENT_ADMIN_ROLE = "DEPARTMENT_ADMIN";
    private static final long MAX_STUDENTS_PER_DEPARTMENT = 50;

    private final StudentRepository repository;
    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(
            StudentRepository repository,
            DepartmentRepository departmentRepository,
            AppUserRepository appUserRepository,
            RefreshTokenRepository refreshTokenRepository,
            CourseEnrollmentRepository courseEnrollmentRepository,
            PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.departmentRepository = departmentRepository;
        this.appUserRepository = appUserRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.courseEnrollmentRepository = courseEnrollmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Student> getAllStudents(String username) {
        AppUser actor = findActor(username);
        if (USER_ROLE.equals(actor.getRole())) {
            return List.of(requireLinkedStudent(actor));
        }

        Department department = requireDepartmentAdmin(actor);
        return repository.findByDepartment_Id(department.getId());
    }

    @Transactional(readOnly = true)
    public Student getOwnStudent(String username) {
        AppUser actor = findActor(username);
        if (!USER_ROLE.equals(actor.getRole())) {
            throw new AccessDeniedException("A student account is required");
        }
        return requireLinkedStudent(actor);
    }

    public Student getStudentbyID(int id, String username) {
        AppUser actor = findActor(username);
        return findStudentForActor(id, actor);
    }

    public List<Student> getStudentbyName(String name, String username) {
        AppUser actor = findActor(username);
        if (USER_ROLE.equals(actor.getRole())) {
            return repository.findByName(name);
        }

        Department department = requireDepartmentAdmin(actor);
        return repository.findByNameAndDepartment_Id(name, department.getId());
    }

    public List<Student> getStudentbyNameIgnore(String name, String username) {
        AppUser actor = findActor(username);
        if (USER_ROLE.equals(actor.getRole())) {
            return repository.findByNameContainingIgnoreCase(name);
        }

        Department department = requireDepartmentAdmin(actor);
        return repository.findByNameContainingIgnoreCaseAndDepartment_Id(
                name, department.getId());
    }

    public List<Student> findByEmail(String email, String username) {
        AppUser actor = findActor(username);
        if (USER_ROLE.equals(actor.getRole())) {
            return repository.findByEmailIgnoreCase(email);
        }

        Department department = requireDepartmentAdmin(actor);
        return repository.findByEmailIgnoreCaseAndDepartment_Id(
                email, department.getId());
    }

    public List<Student> findCgpaGreater(double cgpa, String username) {
        AppUser actor = findActor(username);
        if (USER_ROLE.equals(actor.getRole())) {
            return repository.findByCgpaGreaterThan(cgpa);
        }

        Department department = requireDepartmentAdmin(actor);
        return repository.findByCgpaGreaterThanAndDepartment_Id(
                cgpa, department.getId());
    }

    public List<Student> findbyDepAndCgpa(
            String departmentName, double cgpa, String username) {
        AppUser actor = findActor(username);
        return scopeToActorDepartment(
                repository.findByDepartmentNameAndCgpa(departmentName, cgpa),
                actor
        );
    }

    public List<Student> getStudentbyNameandDep(
            String name, Integer departmentId, String username) {
        AppUser actor = findActor(username);
        if (USER_ROLE.equals(actor.getRole())) {
            return repository.findByNameAndDepartment_Id(name, departmentId);
        }

        Department department = requireDepartmentAdmin(actor);
        if (!Objects.equals(departmentId, department.getId())) {
            throw new AccessDeniedException(
                    "Department admins can only search their assigned department");
        }

        return repository.findByNameAndDepartment_Id(name, department.getId());
    }

    @Transactional
    public Student addStudent(
            String name,
            Integer departmentId,
            Double cgpa,
            String email,
            String actorUsername,
            String registerNumber,
            String rawPassword) {
        AppUser actor = findActor(actorUsername);
        Department assignedDepartment = requireDepartmentAdmin(actor);
        if (!Objects.equals(departmentId, assignedDepartment.getId())) {
            throw new AccessDeniedException(
                    "Department admins can only add students to their assigned department");
        }

        String normalizedName = name.trim();
        String normalizedEmail = email.trim();
        String normalizedUsername = normalizedEmail.toLowerCase(Locale.ROOT);

        if (repository.existsByNameIgnoreCase(normalizedName)) {
            throw new StudentAlreadyExistsException(
                    "A student with this name already exists");
        }

        if (repository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new StudentAlreadyExistsException(
                    "A student with this email already exists");
        }

        if (appUserRepository.existsByUsername(normalizedUsername)) {
            throw new UsernameAlreadyExistsException(
                    "An account already exists with this email");
        }

        if (rawPassword == null
                || rawPassword.isBlank()
                || rawPassword.length() < 12
                || rawPassword.length() > 64) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must be 12 to 64 characters");
        }

        int passwordByteLength = rawPassword.getBytes(
                java.nio.charset.StandardCharsets.UTF_8).length;
        if (passwordByteLength > 72) {
            throw new PasswordTooLongException(
                    "Password must not exceed 72 UTF-8 bytes");
        }

        String normalizedRegisterNumber =
                registerNumber.trim().toUpperCase(Locale.ROOT);
        repository.findByRegisterNumberIgnoreCase(normalizedRegisterNumber)
                .ifPresent(existing -> {
                    throw new StudentAlreadyExistsException(
                            "This register number is already used");
                });

        Department lockedDepartment = departmentRepository
                .findByIdForUpdate(assignedDepartment.getId())
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with id " + assignedDepartment.getId()));

        ensureDepartmentHasCapacity(lockedDepartment.getId());

        Student student = new Student(
                null,
                normalizedName,
                lockedDepartment,
                cgpa,
                normalizedEmail
        );
        student.setRegisterNumber(normalizedRegisterNumber);
        Student savedStudent = repository.save(student);

        AppUser studentAccount = new AppUser(
                normalizedUsername,
                passwordEncoder.encode(rawPassword)
        );
        studentAccount.setEmail(normalizedEmail);
        studentAccount.setStudent(savedStudent);
        appUserRepository.save(studentAccount);

        return savedStudent;
    }

    @Transactional
    public Student updateStudent(
            int id,
            String name,
            Integer departmentId,
            Double cgpa,
            String email,
            String username) {
        AppUser actor = findActor(username);
        requireDepartmentAdmin(actor);
        Student student = findStudentForActor(id, actor);

        Department currentDepartment = student.getDepartment();
        Department targetDepartment;
        if (currentDepartment != null
                && Objects.equals(currentDepartment.getId(), departmentId)) {
            targetDepartment = currentDepartment;
        } else {
            targetDepartment = departmentRepository.findByIdForUpdate(departmentId)
                    .orElseThrow(() -> new DepartmentNotFoundException(
                            "Department not found with id " + departmentId));
            ensureDepartmentHasCapacity(targetDepartment.getId());
        }

        student.setName(name);
        student.setDepartment(targetDepartment);
        student.setCgpa(cgpa);
        student.setEmail(email);

        return repository.save(student);
    }

    @Transactional
    public Student updateStudent(int id, String name, Integer departmentId, Double cgpa,
            String email, String username, String registerNumber) {
        updateStudent(id, name, departmentId, cgpa, email, username);
        return setRegisterNumber(id, registerNumber, username);
    }

    @Transactional
    public Student setRegisterNumber(int id, String registerNumber, String username) {
        AppUser actor = findActor(username);
        requireDepartmentAdmin(actor);
        Student student = findStudentForActor(id, actor);
        String value = registerNumber.trim().toUpperCase(java.util.Locale.ROOT);

        repository.findByRegisterNumberIgnoreCase(value)
                .filter(other -> !other.getId().equals(student.getId()))
                .ifPresent(other -> {
                    throw new StudentAlreadyExistsException(
                            "This register number is already used");
                });

        student.setRegisterNumber(value);
        return repository.save(student);
    }

    @Transactional
    public void deleteStudent(int id, String username) {
        AppUser actor = findActor(username);
        requireDepartmentAdmin(actor);
        Student student = findStudentForActor(id, actor);

        courseEnrollmentRepository.deleteAllByStudent_Id(student.getId());
        appUserRepository.findByStudent_Id(student.getId()).ifPresent(studentAccount -> {
            refreshTokenRepository.deleteAllByAppUser_Id(studentAccount.getId());
            appUserRepository.delete(studentAccount);
        });
        repository.delete(student);
    }

    private AppUser findActor(String username) {
        if (username == null || username.isBlank()) {
            throw new AccessDeniedException("Authenticated user is required");
        }

        return appUserRepository.findByUsername(username)
                .orElseThrow(() ->
                        new AccessDeniedException("Authenticated user was not found"));
    }

    private Department requireDepartmentAdmin(AppUser actor) {
        if (!DEPARTMENT_ADMIN_ROLE.equals(actor.getRole())
                || actor.getDepartment() == null) {
            throw new AccessDeniedException(
                    "A department admin account is required for this operation");
        }

        return actor.getDepartment();
    }

    private Student findStudentForActor(int id, AppUser actor) {
        if (USER_ROLE.equals(actor.getRole())) {
            Student ownStudent = requireLinkedStudent(actor);
            if (!Objects.equals(ownStudent.getId(), id)) {
                throw new StudentNotFoundException(
                        "Student not found with id " + id);
            }
            return ownStudent;
        }

        Department department = requireDepartmentAdmin(actor);
        Student student = repository.findById(id).orElseThrow(
                () -> new StudentNotFoundException(
                        "Student not found with id " + id));

        if (student.getDepartment() == null
                || !Objects.equals(
                        student.getDepartment().getId(), department.getId())) {
            throw new StudentNotFoundException(
                    "Student not found with id " + id);
        }

        return student;
    }

    private Student requireLinkedStudent(AppUser actor) {
        Student student = actor.getStudent();
        if (student == null || student.getDepartment() == null) {
            throw new AccessDeniedException(
                    "Account is not linked to a student department");
        }
        return student;
    }

    private List<Student> scopeToActorDepartment(
            List<Student> students, AppUser actor) {
        if (USER_ROLE.equals(actor.getRole())) {
            return students;
        }

        Department department = requireDepartmentAdmin(actor);
        return students.stream()
                .filter(student -> student.getDepartment() != null
                        && Objects.equals(
                                student.getDepartment().getId(), department.getId()))
                .toList();
    }

    private void ensureDepartmentHasCapacity(Integer departmentId) {
        if (repository.countByDepartment_Id(departmentId)
                >= MAX_STUDENTS_PER_DEPARTMENT) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A department cannot have more than 50 students");
        }
    }
}
