package com.schoolportal.studentSection.attendance.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.schoolportal.studentSection.attendance.dto.AttendanceRequestDto;
import com.schoolportal.studentSection.attendance.dto.AttendanceResponseDto;
import com.schoolportal.studentSection.attendance.dto.ClockInOutRequestDto;
import com.schoolportal.studentSection.attendance.entity.Attendance;
import com.schoolportal.studentSection.attendance.exception.AttendanceNotFoundException;
import com.schoolportal.studentSection.attendance.exception.InvalidAttendanceException;
import com.schoolportal.studentSection.attendance.repository.AttendanceRepository;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository repo;
    private final LocalTime expectedClockIn;
    private final int graceMinutes;

    public AttendanceServiceImpl(
            AttendanceRepository repo,
            @Value("${attendance.expected-clock-in:09:00}") String expectedClockIn,
            @Value("${attendance.grace-minutes:15}") int graceMinutes) {

        this.repo = repo;

        try {
            this.expectedClockIn = LocalTime.parse(expectedClockIn);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "attendance.expected-clock-in must use HH:mm format.", ex);
        }

        if (graceMinutes < 0) {
            throw new IllegalArgumentException(
                    "attendance.grace-minutes cannot be negative.");
        }

        this.graceMinutes = graceMinutes;
    }

    @Override
    public AttendanceResponseDto markAttendance(AttendanceRequestDto request) {

        String role = resolveRole(null);

        String personId = resolvePersonId(
                request.getPersonId(),
                request.getStudentId(),
                request.getEmail()
        );

        Attendance attendance = findAttendance(
                role, personId, request.getDate())
                .orElse(createAttendance(
                        role, personId, request.getEmail(), request.getDate()));

        String status = request.getStatus() == null
                ? "" : request.getStatus().trim().toUpperCase();

        if (!status.equals("PRESENT")
                && !status.equals("ABSENT")
                && !status.equals("HALF_DAY")) {

            throw new InvalidAttendanceException(
                    "Status must be PRESENT, ABSENT, or HALF_DAY.");
        }

        attendance.setStatus(status);
        attendance.setRole(role);
        attendance.setPersonId(personId);
        attendance.setEmail(request.getEmail());

        return mapToResponse(repo.save(attendance));
    }

    @Override
    public AttendanceResponseDto clockIn(ClockInOutRequestDto request) {

        String role = resolveRole(request.getRole());

        String personId = resolvePersonId(
                request.getPersonId(),
                request.getStudentId(),
                request.getEmail()
        );

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

        Optional<Attendance> existing =
                findAttendance(role, personId, today);

        if (existing.isPresent()
                && existing.get().getClockInTime() != null) {

            throw new InvalidAttendanceException(
                    "Person has already clocked in today.");
        }

        Attendance attendance = existing.orElse(
                createAttendance(role, personId, request.getEmail(), today));

        LocalDateTime now =
                LocalDateTime.now(ZoneId.of("Asia/Kolkata"));

        attendance.setClockInTime(now);
        attendance.setStatus("PENDING");
        attendance.setRole(role);
        attendance.setPersonId(personId);
        attendance.setEmail(request.getEmail());

        attendance.setLate(
                now.toLocalTime().isAfter(
                        expectedClockIn.plusMinutes(graceMinutes)));

        return mapToResponse(repo.save(attendance));
    }

    private Attendance createAttendance(
            String role, String personId, String email, LocalDate date) {

        Attendance attendance = new Attendance();

        attendance.setRole(role);
        attendance.setPersonId(personId);
        attendance.setStudentId(
                "STUDENT".equals(role) ? personId : null);
        attendance.setEmail(email);
        attendance.setDate(date);

        return attendance;
    }

    @Override
    public AttendanceResponseDto clockOut(ClockInOutRequestDto request) {

        String role = resolveRole(request.getRole());

        String personId = resolvePersonId(
                request.getPersonId(),
                request.getStudentId(),
                request.getEmail()
        );

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

        Attendance attendance = findAttendance(role, personId, today)
                .orElseThrow(() -> new AttendanceNotFoundException(
                        "No clock-in record found for person today: " + personId
                ));

        if (attendance.getClockOutTime() != null) {
            throw new InvalidAttendanceException(
                    "Person has already clocked out today.");
        }

        if (attendance.getClockInTime() == null) {
            throw new InvalidAttendanceException(
                    "Person has not clocked in today.");
        }

        LocalDateTime clockOut =
                LocalDateTime.now(ZoneId.of("Asia/Kolkata"));

        attendance.setClockOutTime(clockOut);

        long workedMinutes = Duration.between(
                attendance.getClockInTime(),
                clockOut
        ).toMinutes();

        attendance.setWorkedMinutes(Math.max(0, workedMinutes));

        if (workedMinutes >= 420) {
            attendance.setStatus("PRESENT");
        } else {
            attendance.setStatus("HALF_DAY");
        }

        attendance.setRole(role);
        attendance.setPersonId(personId);

        return mapToResponse(repo.save(attendance));
    }

    @Override
    public List<AttendanceResponseDto> getByStudent(String studentId) {

        return repo.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<AttendanceResponseDto> getByRoleAndPerson(
            String role, String personId) {

        String normalizedRole = resolveRole(role);

        return repo.findByRoleAndPersonId(normalizedRole, personId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private Optional<Attendance> findAttendance(
            String role, String personId, LocalDate date) {

        Optional<Attendance> roleAttendance =
                repo.findByRoleAndPersonIdAndDate(
                        role, personId, date);

        if (roleAttendance.isPresent()) {
            return roleAttendance;
        }

        if ("STUDENT".equals(role)) {
            return repo.findByStudentIdAndDate(personId, date);
        }

        return Optional.empty();
    }

    private String resolveRole(String role) {

        String normalized = role == null
                ? "STUDENT" : role.trim().toUpperCase();

        if (!normalized.equals("STUDENT")
                && !normalized.equals("TEACHER")) {

            throw new InvalidAttendanceException(
                    "Role must be STUDENT or TEACHER.");
        }

        return normalized;
    }

    private String resolvePersonId(
            String personId, String studentId, String email) {

        String resolved = personId != null && !personId.isBlank()
                ? personId.trim()
                : studentId != null && !studentId.isBlank()
                  ? studentId.trim()
                  : email != null && !email.isBlank()
                    ? email.trim() : "";

        if (resolved.isBlank()) {
            throw new InvalidAttendanceException(
                    "personId, studentId, or email is required.");
        }

        return resolved;
    }

    private AttendanceResponseDto mapToResponse(Attendance attendance) {

        String role = attendance.getRole() == null
                ? "STUDENT" : attendance.getRole();

        String personId = attendance.getPersonId() == null
                ? attendance.getStudentId()
                : attendance.getPersonId();

        int presentDayCount = 0;

        if (personId != null) {

            List<Attendance> records =
                    repo.findByRoleAndPersonId(role, personId);

            if (records.isEmpty() && "STUDENT".equals(role)) {
                records = repo.findByStudentId(personId);
            }

            presentDayCount = (int) records.stream()
                    .filter(record ->
                            "PRESENT".equalsIgnoreCase(record.getStatus()))
                    .filter(record -> record.getClockInTime() != null)
                    .filter(record -> record.getClockOutTime() != null)
                    .filter(record -> record.getDate() != null)
                    .map(Attendance::getDate)
                    .distinct()
                    .count();
        }

        AttendanceResponseDto response = new AttendanceResponseDto();

        response.setId(attendance.getId());
        response.setStudentId(attendance.getStudentId());
        response.setPersonId(personId);
        response.setRole(role);
        response.setEmail(attendance.getEmail());
        response.setDate(attendance.getDate());
        response.setStatus(attendance.getStatus());
        response.setClockInTime(attendance.getClockInTime());
        response.setClockOutTime(attendance.getClockOutTime());
        response.setWorkedMinutes(attendance.getWorkedMinutes());
        response.setWorkedHours(attendance.getWorkedMinutes() / 60.0);
        response.setLate(attendance.isLate());
        response.setPresentDayCount(presentDayCount);

        return response;
    }
}