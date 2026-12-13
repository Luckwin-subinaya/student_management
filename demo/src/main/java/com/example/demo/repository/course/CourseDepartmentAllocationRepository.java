package com.example.demo.repository.course;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.course.CourseDepartmentAllocation;

public interface CourseDepartmentAllocationRepository
        extends JpaRepository<CourseDepartmentAllocation, Long> {

    List<CourseDepartmentAllocation> findByDepartment_IdAndCourse_ActiveTrueOrderByCourse_NameAsc(
            Integer departmentId);

    Optional<CourseDepartmentAllocation> findByCourse_IdAndDepartment_Id(
            Long courseId,
            Integer departmentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select allocation
            from CourseDepartmentAllocation allocation
            where allocation.course.id = :courseId
              and allocation.department.id = :departmentId
            """)
    Optional<CourseDepartmentAllocation> findForEnrollment(
            @Param("courseId") Long courseId,
            @Param("departmentId") Integer departmentId);
}
