package com.example.demo.repository.course;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.course.Course;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCodeIgnoreCase(String code);

    List<Course> findByActiveTrueOrderByNameAsc();

    Optional<Course> findByIdAndActiveTrue(Long id);
}
