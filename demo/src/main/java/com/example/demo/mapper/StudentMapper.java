package com.example.demo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.demo.dto.student.StudentResponse;
import com.example.demo.model.student.Student;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "department", expression = "java(student.getDepartment() == null ? null : student.getDepartment().getDepartment())")
    StudentResponse toResponse(Student student);
}
