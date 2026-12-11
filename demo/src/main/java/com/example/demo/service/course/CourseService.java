package com.example.demo.service.course;

import com.example.demo.dto.course.CourseAvailabilityResponse;
import com.example.demo.dto.course.CourseCreateRequest;
import com.example.demo.dto.course.CourseCreateRequest.DepartmentShare;
import com.example.demo.exception.DepartmentNotFoundException;
import com.example.demo.model.auth.AppUser;
import com.example.demo.model.course.Course;
import com.example.demo.model.course.CourseDepartmentAllocation;
import com.example.demo.model.department.Department;
import com.example.demo.model.student.Student;
import com.example.demo.repository.auth.AppUserRepository;
import com.example.demo.repository.course.CourseDepartmentAllocationRepository;
import com.example.demo.repository.course.CourseRepository;
import com.example.demo.repository.department.DepartmentRepository;
import com.example.demo.repository.enrollment.CourseEnrollmentRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final CourseDepartmentAllocationRepository allocationRepository;
    private final CourseEnrollmentRepository enrollmentRepository;
    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;

    public CourseService(
            CourseRepository courseRepository,
            CourseDepartmentAllocationRepository allocationRepository,
            CourseEnrollmentRepository enrollmentRepository,
            DepartmentRepository departmentRepository,
            AppUserRepository appUserRepository) {
        this.courseRepository = courseRepository;
        this.allocationRepository = allocationRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.departmentRepository = departmentRepository;
        this.appUserRepository = appUserRepository;
    }

    @Transactional
    public void createCourse(
            CourseCreateRequest request,
            String actorUsername) {
        requireSuperadmin(actorUsername);

        String code = request.code().trim().toUpperCase();
        String name = request.name().trim();

        if (courseRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A course already exists with code " + code);
        }

        validateAllocations(request.allocations());

        Course course = courseRepository.save(
                new Course(code, name, request.totalSeats()));

        Map<Integer, Integer> seatLimits =
                calculateSeatLimits(request.totalSeats(), request.allocations());

        List<CourseDepartmentAllocation> allocations = new ArrayList<>();
        for (DepartmentShare share : request.allocations()) {
            Department department = departmentRepository
                    .findById(share.departmentId())
                    .orElseThrow(() -> new DepartmentNotFoundException(
                            "Department not found with id " + share.departmentId()));

            allocations.add(new CourseDepartmentAllocation(
                    course,
                    department,
                    share.percentage(),
                    seatLimits.get(share.departmentId())
            ));
        }

        allocationRepository.saveAll(allocations);
    }

    @Transactional(readOnly = true)
    public List<CourseAvailabilityResponse> listAvailableCourses(String username) {
        Student student = requireStudent(username);
        Integer departmentId = student.getDepartment().getId();

        return courseRepository.findByActiveTrueOrderByNameAsc()
                .stream()
                .flatMap(course -> allocationRepository
                        .findByCourse_IdAndDepartment_Id(
                                course.getId(),
                                departmentId
                        )
                        .stream()
                        .filter(allocation -> allocation.getSeatLimit() > 0)
                        .map(allocation -> {
                            long enrolled = enrollmentRepository
                                    .countByCourse_IdAndStudent_Department_Id(
                                            course.getId(),
                                            departmentId
                                    );

                            return new CourseAvailabilityResponse(
                                    course.getId(),
                                    course.getCode(),
                                    course.getName(),
                                    course.getTotalSeats(),
                                    allocation.getAllocationPercent(),
                                    allocation.getSeatLimit(),
                                    enrolled,
                                    Math.max(
                                            0,
                                            allocation.getSeatLimit() - enrolled
                                    )
                            );
                        }))
                .toList();
    }

    @Transactional(readOnly = true)
    public Student requireStudent(String username) {
        AppUser appUser = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Account is not linked to a student"));

        Student student = appUser.getStudent();
        if (!"USER".equals(appUser.getRole())
                || student == null
                || student.getDepartment() == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is not linked to a student department");
        }

        return student;
    }

    private void validateAllocations(List<DepartmentShare> allocations) {
        Set<Integer> departmentIds = new HashSet<>();
        int percentageTotal = 0;

        for (DepartmentShare share : allocations) {
            if (!departmentIds.add(share.departmentId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Each department can only be listed once");
            }
            percentageTotal += share.percentage();
        }

        if (percentageTotal != 100) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Department allocation percentages must total 100");
        }
    }

    private Map<Integer, Integer> calculateSeatLimits(
            int totalSeats,
            List<DepartmentShare> allocations) {
        Map<Integer, Integer> seatLimits = new HashMap<>();
        List<SeatRemainder> remainders = new ArrayList<>();
        int assignedSeats = 0;

        for (DepartmentShare share : allocations) {
            int weightedSeats = totalSeats * share.percentage();
            int baseSeats = weightedSeats / 100;
            int remainder = weightedSeats % 100;

            seatLimits.put(share.departmentId(), baseSeats);
            assignedSeats += baseSeats;
            remainders.add(new SeatRemainder(
                    share.departmentId(),
                    remainder
            ));
        }

        remainders.sort(
                Comparator.comparingInt(SeatRemainder::remainder)
                        .reversed()
                        .thenComparingInt(SeatRemainder::departmentId)
        );

        int remainingSeats = totalSeats - assignedSeats;
        for (int index = 0; index < remainingSeats; index++) {
            Integer departmentId = remainders.get(index).departmentId();
            seatLimits.merge(departmentId, 1, Integer::sum);
        }

        return seatLimits;
    }

    private void requireSuperadmin(String username) {
        AppUser actor = appUserRepository
                .findByUsername(username.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() ->
                        new AccessDeniedException("Authenticated user was not found"));

        if (!"SUPERADMIN".equals(actor.getRole())) {
            throw new AccessDeniedException(
                    "Only the superadmin can create courses");
        }
    }

    private record SeatRemainder(Integer departmentId, int remainder) {
    }
}
