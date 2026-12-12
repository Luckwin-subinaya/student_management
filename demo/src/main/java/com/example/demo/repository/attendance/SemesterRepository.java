package com.example.demo.repository.attendance;

import com.example.demo.model.attendance.Semester;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SemesterRepository extends JpaRepository<Semester, Integer> {

    List<Semester> findByDepartment_IdOrderByAcademicYearDescSemesterNumberAsc(Integer departmentId);

    boolean existsByDepartment_IdAndSemesterNumberAndAcademicYear(
            Integer departmentId, int semesterNumber, String academicYear);

    /** Row lock: two uploads for one semester cannot run at the same time. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Semester s where s.id = :id")
    Optional<Semester> findByIdForUpdate(@Param("id") Integer id);
}
