package com.example.demo.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.example.demo.dto.StudentResponse;
import com.example.demo.model.Student;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "department", source = "department.department")
    StudentResponse toResponse(Student student);
}
