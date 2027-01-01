package com.schoolportal.studentSection.student.service;

import com.schoolportal.studentSection.student.dto.StudentRequestDto;
import com.schoolportal.studentSection.student.dto.StudentResponseDto;
import com.schoolportal.studentSection.student.entity.Student;
import com.schoolportal.studentSection.student.exception.StudentNotFoundException;
import com.schoolportal.studentSection.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository repo;

    public StudentServiceImpl(StudentRepository repo) {
        this.repo = repo;
    }

    @Override
    public StudentResponseDto create(StudentRequestDto request) {
        Student student = new Student();
        student.setName(request.name());
        student.setClassName(request.className());
        student.setEmail(request.email());

        Student saved = repo.save(student);
        return toResponseDto(saved);
    }

    @Override
    public List<StudentResponseDto> getAll() {
        return repo.findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public StudentResponseDto getById(String id) {
        Student student = repo.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));
        return toResponseDto(student);
    }
    @Override
    public StudentResponseDto patch(String id, StudentRequestDto request) {
        Student student = repo.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with id: " + id));

        if (request.name() != null && !request.name().isBlank()) {
            student.setName(request.name());
        }
        if (request.className() != null && !request.className().isBlank()) {
            student.setClassName(request.className());
        }
        if (request.email() != null && !request.email().isBlank()) {
            student.setEmail(request.email());
        }

        Student updated = repo.save(student);
        return toResponseDto(updated);
    }

    private StudentResponseDto toResponseDto(Student student) {
        return new StudentResponseDto(
                student.getId(),
                student.getName(),
                student.getClassName(),
                student.getEmail()
        );
    }
}