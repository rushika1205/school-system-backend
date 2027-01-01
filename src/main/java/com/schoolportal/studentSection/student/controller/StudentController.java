package com.schoolportal.studentSection.student.controller;

import com.schoolportal.studentSection.student.dto.StudentRequestDto;
import com.schoolportal.studentSection.student.dto.StudentResponseDto;
import com.schoolportal.studentSection.student.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<StudentResponseDto> create(@RequestBody StudentRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @GetMapping
    public ResponseEntity<List<StudentResponseDto>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentResponseDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(service.getById(id));
    }
    @PatchMapping("/{id}")
    public ResponseEntity<StudentResponseDto> patch(@PathVariable String id, @RequestBody StudentRequestDto request) {
        return ResponseEntity.ok(service.patch(id, request));
    }
}