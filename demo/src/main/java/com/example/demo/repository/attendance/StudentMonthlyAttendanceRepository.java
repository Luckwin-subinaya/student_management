package com.example.demo.repository.attendance;

import com.example.demo.model.student.StudentMonthlyAttendance;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentMonthlyAttendanceRepository
        extends JpaRepository<StudentMonthlyAttendance, Integer> {

    List<StudentMonthlyAttendance> findBySemester_IdAndStudent_IdInOrderByIdAsc(
            Integer semesterId, Collection<Integer> studentIds);

    List<StudentMonthlyAttendance> findByStudent_IdAndSemester_IdOrderByIdAsc(
            Integer studentId, Integer semesterId);

    boolean existsByStudent_IdAndSemester_Id(Integer studentId, Integer semesterId);
}
