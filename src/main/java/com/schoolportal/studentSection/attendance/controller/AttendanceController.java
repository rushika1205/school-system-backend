package com.schoolportal.studentSection.attendance.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.schoolportal.studentSection.attendance.dto.AttendanceRequestDto;
import com.schoolportal.studentSection.attendance.dto.AttendanceResponseDto;
import com.schoolportal.studentSection.attendance.dto.ClockInOutRequestDto;
import com.schoolportal.studentSection.attendance.service.AttendanceService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping
    public ResponseEntity<AttendanceResponseDto> markAttendance(
            @Valid @RequestBody AttendanceRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.markAttendance(request));
    }

    @PostMapping("/clock-in")
    public ResponseEntity<AttendanceResponseDto> clockIn(
            @Valid @RequestBody ClockInOutRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.clockIn(request));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<AttendanceResponseDto> clockOut(
            @Valid @RequestBody ClockInOutRequestDto request) {
        return ResponseEntity.ok(attendanceService.clockOut(request));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<AttendanceResponseDto>> getByStudent(
            @PathVariable("studentId") String studentId) {
        return ResponseEntity.ok(attendanceService.getByStudent(studentId));
    }

    @GetMapping("/{role}/{personId}")
    public ResponseEntity<List<AttendanceResponseDto>> getByRoleAndPerson(
            @PathVariable("role") String role,
            @PathVariable("personId") String personId) {
        return ResponseEntity.ok(attendanceService.getByRoleAndPerson(role, personId));
    }
}
