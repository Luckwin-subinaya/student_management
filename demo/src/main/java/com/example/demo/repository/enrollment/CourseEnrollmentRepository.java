package com.example.demo.repository.enrollment;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.enrollment.CourseEnrollment;

public interface CourseEnrollmentRepository
        extends JpaRepository<CourseEnrollment, Long> {

    boolean existsByCourse_IdAndStudent_Id(Long courseId, Integer studentId);

    long countByCourse_IdAndStudent_Department_Id(
            Long courseId,
            Integer departmentId);

    void deleteAllByStudent_Id(Integer studentId);
}
