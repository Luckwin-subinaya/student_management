package com.example.demo.repository.department;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.department.Department;

public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    @Query("select count(d) from Department d "
            + "where lower(d.dep_name) = lower(:departmentName)")
    long countByDepartmentNameIgnoreCase(
            @Param("departmentName") String departmentName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Department d where d.id = :departmentId")
    Optional<Department> findByIdForUpdate(
            @Param("departmentId") Integer departmentId);
}
