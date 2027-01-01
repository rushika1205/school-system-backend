package com.schoolportal.studentSection.fee.controller;

import java.util.List;

import com.schoolportal.studentSection.fee.repository.FeeRepository;
import com.schoolportal.studentSection.fee.entity.Fee;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/fees")
public class FeeController {
    private final FeeRepository repo;

    public FeeController(FeeRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public Fee addFee(@RequestBody Fee fee) {
        return repo.save(fee);
    }

    @GetMapping("/student/{studentId}")
    public List<Fee> getByStudent(@PathVariable String studentId) {
        return repo.findByStudentId(studentId);
    }

    @GetMapping("/balance/{studentId}")
    public double getBalance(@PathVariable String studentId) {
        return repo.findByStudentId(studentId).stream()
                .mapToDouble(Fee::getBalance)
                .sum();
    }
}
