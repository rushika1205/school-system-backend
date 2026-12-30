
package com.schoolportal.studentSection.exam.controller;

import com.schoolportal.studentSection.exam.dto.ExamRequest;
import com.schoolportal.studentSection.exam.Exam.Exam;
import com.schoolportal.studentSection.exam.service.ser_rule;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ser_rule examService;

    public ExamController(ser_rule examService) {
        this.examService = examService;
    }


    @PostMapping
    public ResponseEntity<Exam> createExam(@RequestBody ExamRequest request) {
        Exam savedExam = examService.createExam(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedExam);
    }


    @GetMapping
    public ResponseEntity<List<Exam>> getAllExams() {
        return ResponseEntity.ok(examService.getAllExams());
    }


    @GetMapping("/{id}")
    public ResponseEntity<Exam> getExamById(@PathVariable String id) {
        return ResponseEntity.ok(examService.getExamById(id));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteExam(@PathVariable String id) {
        examService.deleteExam(id);
        return ResponseEntity.ok("Examform deleted successfully");
    }
}
