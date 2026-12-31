package com.schoolportal.studentSection.admission.controller;



import com.schoolportal.studentSection.admission.dto.StudentAdmissionRequest;
import com.schoolportal.studentSection.admission.dto.StudentAdmissionResponse;
import com.schoolportal.studentSection.admission.entity.AdmissionStatus;
import com.schoolportal.studentSection.admission.service.StudentAdmissionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admissions")
@RequiredArgsConstructor
@Tag(name = "Student Admissions", description = "APIs for 5th to 12th student admission forms")
public class StudentAdmissionController {

    private final StudentAdmissionService admissionService;

    @PostMapping
    @Operation(summary = "Submit a new student admission form")
    public ResponseEntity<StudentAdmissionResponse> createAdmission(
            @Valid @RequestBody StudentAdmissionRequest request) {
        StudentAdmissionResponse created = admissionService.createAdmission(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @Operation(summary = "Get all student admission forms")
    public ResponseEntity<List<StudentAdmissionResponse>> getAllAdmissions() {
        return ResponseEntity.ok(admissionService.getAllAdmissions());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get admission form by ID")
    public ResponseEntity<StudentAdmissionResponse> getAdmissionById(@PathVariable String id) {
        return ResponseEntity.ok(admissionService.getAdmissionById(id));
    }

    @GetMapping("/standard/{standard}")
    @Operation(summary = "Get admission forms by standard (5 to 12)")
    public ResponseEntity<List<StudentAdmissionResponse>> getByStandard(@PathVariable Integer standard) {
        return ResponseEntity.ok(admissionService.getAdmissionsByStandard(standard));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing admission form")
    public ResponseEntity<StudentAdmissionResponse> updateAdmission(
            @PathVariable String id,
            @Valid @RequestBody StudentAdmissionRequest request) {
        return ResponseEntity.ok(admissionService.updateAdmission(id, request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update admission status (PENDING, APPROVED, REJECTED)")
    public ResponseEntity<StudentAdmissionResponse> updateStatus(
            @PathVariable String id,
            @RequestParam AdmissionStatus status) {
        return ResponseEntity.ok(admissionService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an admission form")
    public ResponseEntity<Void> deleteAdmission(@PathVariable String id) {
        admissionService.deleteAdmission(id);
        return ResponseEntity.noContent().build();
    }
}
