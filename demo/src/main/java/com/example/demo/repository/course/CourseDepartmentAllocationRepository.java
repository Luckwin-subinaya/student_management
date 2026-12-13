package com.example.demo.repository.course;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.course.CourseDepartmentAllocation;
import com.example.demo.dto.course.AdminDepartmentCourseResponse;

public interface CourseDepartmentAllocationRepository
        extends JpaRepository<CourseDepartmentAllocation, Long> {

    @Query("""
            select new com.example.demo.dto.course.AdminDepartmentCourseResponse(
                department.id,
                department.dep_name,
                course.id,
                course.code,
                course.name,
                course.totalSeats,
                allocation.allocationPercent,
                allocation.seatLimit,
                (select count(enrollment)
                 from CourseEnrollment enrollment
                 where enrollment.course.id = course.id
                   and enrollment.student.department.id = department.id),
                course.active
            )
            from CourseDepartmentAllocation allocation
            join allocation.department department
            join allocation.course course
            order by department.dep_name, course.name
            """)
    List<AdminDepartmentCourseResponse> findAllCourseAllocationsForAdmin();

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
