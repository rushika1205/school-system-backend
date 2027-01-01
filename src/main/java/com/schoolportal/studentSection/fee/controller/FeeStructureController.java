package com.schoolportal.studentSection.fee.controller;

import java.util.List;

import com.schoolportal.studentSection.fee.entityStructure.FeeStructure;
import com.schoolportal.studentSection.fee.repository.FeeStructureRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fees/structure")
public class FeeStructureController {

    private final FeeStructureRepository repository;

    public FeeStructureController(FeeStructureRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<FeeStructure> create(@RequestBody FeeStructure request) {
        validate(request);
        if (repository.findByStandard(request.getStandard()).isPresent()) {
            throw new IllegalArgumentException(
                    "Fee structure already exists for standard " + request.getStandard());
        }
        request.calculateTotal();
        return ResponseEntity.ok(repository.save(request));
    }

    @PutMapping("/{standard}")
    public ResponseEntity<FeeStructure> update(
            @PathVariable Integer standard,
            @RequestBody FeeStructure request) {
        validate(request);
        FeeStructure existing = repository.findByStandard(standard)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No fee structure exists for standard " + standard));
        existing.setStandard(standard);
        existing.setTuitionFee(request.getTuitionFee());
        existing.setGymFee(request.getGymFee());
        existing.setAnnualFee(request.getAnnualFee());
        existing.calculateTotal();
        return ResponseEntity.ok(repository.save(existing));
    }

    @GetMapping
    public List<FeeStructure> getAll() {
        return repository.findAll();
    }

    @GetMapping("/{standard}")
    public ResponseEntity<FeeStructure> getByStandard(@PathVariable Integer standard) {
        return repository.findByStandard(standard)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No fee structure exists for standard " + standard));
    }

    private void validate(FeeStructure request) {
        if (request.getStandard() == null || request.getStandard() < 5 || request.getStandard() > 12) {
            throw new IllegalArgumentException("Standard must be between 5 and 12.");
        }
        if (request.getTuitionFee() < 0 || request.getGymFee() < 0 || request.getAnnualFee() < 0) {
            throw new IllegalArgumentException("Fee values cannot be negative.");
        }
    }
}
