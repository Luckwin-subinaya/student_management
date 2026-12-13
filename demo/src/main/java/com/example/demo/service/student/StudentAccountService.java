package com.example.demo.service.student;

import com.example.demo.dto.student.StudentAccountRequest;
import com.example.demo.dto.student.StudentAccountResponse;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.student.Student;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.student.StudentRepository;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StudentAccountService {

    private final AppUserRepository appUserRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentAccountService(
            AppUserRepository appUserRepository,
            StudentRepository studentRepository,
            PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public StudentAccountResponse createOrLink(
            Integer studentId,
            StudentAccountRequest request) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Student not found with id " + studentId));

        if (appUserRepository.existsByStudent_Id(studentId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This student already has a login account");
        }

        String email = student.getEmail().trim().toLowerCase(Locale.ROOT);
        AppUser appUser = appUserRepository.findByUsername(email).orElse(null);

        if (appUser != null) {
            if (!"USER".equals(appUser.getRole()) || appUser.getStudent() != null) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "This account cannot be linked to the student");
            }

            appUser.setEmail(email);
            appUser.setStudent(student);
        } else {
            String password = request.password();
            if (password == null || password.isBlank()
                    || password.length() < 12 || password.length() > 64) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "A new account needs a password of 12 to 64 characters");
            }

            int passwordBytes = password.getBytes(StandardCharsets.UTF_8).length;
            if (passwordBytes > 72) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Password must not exceed 72 UTF-8 bytes");
            }

            appUser = new AppUser(email, passwordEncoder.encode(password));
            appUser.setEmail(email);
            appUser.setStudent(student);
        }

        appUserRepository.save(appUser);
        return new StudentAccountResponse(email, studentId);
    }
}
