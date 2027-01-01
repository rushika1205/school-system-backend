package com.schoolportal.studentSection.student.service;

import com.schoolportal.studentSection.student.dto.StudentRequestDto;
import com.schoolportal.studentSection.student.dto.StudentResponseDto;

import java.util.List;

public interface StudentService {
    StudentResponseDto create(StudentRequestDto request);
    List<StudentResponseDto> getAll();
    StudentResponseDto getById(String id);
    StudentResponseDto patch(String id, StudentRequestDto request);
}