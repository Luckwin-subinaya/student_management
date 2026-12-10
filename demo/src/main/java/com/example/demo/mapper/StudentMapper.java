package com.example.demo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.demo.dto.student.StudentResponse;
import com.example.demo.model.student.Student;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "departmentId", source = "department.id")
    @Mapping(target = "department", source = "department.department")
    @Mapping(target = "registerNumber", source = "registerNumber")
    @Mapping(target = "semesterAttendance", source = "semesterAttendance")
    StudentResponse toResponse(Student student);
}
