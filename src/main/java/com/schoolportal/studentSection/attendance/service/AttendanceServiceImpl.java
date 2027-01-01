
package com.schoolportal.studentSection.attendance.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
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

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    public AttendanceServiceImpl(
            AttendanceRepository repo,
            @Value("${attendance.expected-clock-in:09:00}") String expectedClockIn,
            @Value("${attendance.grace-minutes:15}") int graceMinutes) {

        this.repo = repo;

        try {
            this.expectedClockIn = LocalTime.parse(expectedClockIn);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Expected clock-in time must use HH:mm format.", ex);
        }

        if (graceMinutes < 0) {
            throw new IllegalArgumentException(
                    "Grace minutes cannot be negative.");
        }

        this.graceMinutes = graceMinutes;
    }

    @Override
    public AttendanceResponseDto markAttendance(
            AttendanceRequestDto request) {

        String role = getLoggedInRole();
        String id = resolveId(request.getId());

        if (request.getDate() == null) {
            throw new InvalidAttendanceException(
                    "Attendance date is required.");
        }

        String status = request.getStatus() == null
                ? ""
                : request.getStatus().trim().toUpperCase();

        if (!status.equals("PRESENT")
                && !status.equals("ABSENT")
                && !status.equals("HALF_DAY")) {

            throw new InvalidAttendanceException(
                    "Status must be PRESENT, ABSENT, or HALF_DAY.");
        }

        Attendance attendance = findAttendance(
                role, id, request.getDate()
        ).orElse(createAttendance(role, id, request.getDate()));

        attendance.setId(id);
        attendance.setRole(role);
        attendance.setDate(request.getDate());
        attendance.setStatus(status);

        return mapToResponse(repo.save(attendance));
    }


    @Override
    public AttendanceResponseDto clockIn(
            ClockInOutRequestDto request) {

        String id = resolveId(request.getId());
        String role = getLoggedInRole();

        LocalDate today = LocalDate.now(INDIA_ZONE);
        LocalDateTime now = LocalDateTime.now(INDIA_ZONE);

        Optional<Attendance> existing =
                findAttendance(role, id, today);

        if (existing.isPresent()
                && existing.get().getClockInTime() != null) {

            throw new InvalidAttendanceException(
                    "Person has already clocked in today.");
        }

        Attendance attendance = existing.orElse(
                createAttendance(role, id, today));

        attendance.setId(id);
        attendance.setRole(role);
        attendance.setDate(today);
        attendance.setClockInTime(now);
        attendance.setStatus("PENDING");

        attendance.setLate(
                now.toLocalTime().isAfter(
                        expectedClockIn.plusMinutes(graceMinutes)));

        return mapToResponse(repo.save(attendance));
    }


    @Override
    public AttendanceResponseDto clockOut(
            ClockInOutRequestDto request) {

        String id = resolveId(request.getId());
        String role = getLoggedInRole();

        LocalDate today = LocalDate.now(INDIA_ZONE);

        Attendance attendance = findAttendance(
                role, id, today
        ).orElseThrow(() -> new AttendanceNotFoundException(
                "No attendance record found for today."));

        if (attendance.getClockInTime() == null) {
            throw new InvalidAttendanceException(
                    "Please clock in first.");
        }

        if (attendance.getClockOutTime() != null) {
            throw new InvalidAttendanceException(
                    "Person has already clocked out today.");
        }

        LocalDateTime clockOut = LocalDateTime.now(INDIA_ZONE);

        attendance.setClockOutTime(clockOut);

        long workedMinutes = Duration.between(
                attendance.getClockInTime(),
                clockOut
        ).toMinutes();

        attendance.setWorkedMinutes(
                Math.max(0, workedMinutes));

        attendance.setStatus(
                workedMinutes >= 1 ? "PRESENT" : "HALF_DAY");

        return mapToResponse(repo.save(attendance));
    }


    @Override
    public List<AttendanceResponseDto> getByStudent(
            String id) {

        id = resolveId(id);

        return repo.findByRoleAndId("STUDENT", id)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    @Override
    public List<AttendanceResponseDto> getByRoleAndPerson(
            String role, String id) {

        String normalizedRole = resolveRole(role);
        id = resolveId(id);

        return repo.findByRoleAndId(normalizedRole, id)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }


    private Attendance createAttendance(
            String role,
            String id,
            LocalDate date) {

        Attendance attendance = new Attendance();

        attendance.setId(id);
        attendance.setRole(role);
        attendance.setDate(date);

        return attendance;
    }


    private Optional<Attendance> findAttendance(
            String role,
            String id,
            LocalDate date) {

        return repo.findByRoleAndIdAndDate(
                role, id, date);
    }


    // Inside AttendanceServiceImpl.java -> getLoggedInRole()
    private String getLoggedInRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new InvalidAttendanceException("User is not authenticated.");
        }
        System.out.println("AUTH NAME: " + auth.getName());
        System.out.println("AUTHORITIES: " + auth.getAuthorities());
        return auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(Objects::nonNull)
                .map(role -> role.trim().toUpperCase().replace("ROLE_", ""))
                .map(role -> role.equals("NONTEACHING") ? "NON_TEACHING" : role)
                .filter(role -> role.equals("STUDENT")
                        || role.equals("TEACHER")
                        || role.equals("HOD")
                        || role.equals("NON_TEACHING")
                        || role.equals("ADMIN"))
                .findFirst()
                .orElseThrow(() -> new InvalidAttendanceException("Invalid user role."));
    }


    private String resolveRole(String role) {

        if (role == null || role.isBlank()) {
            throw new InvalidAttendanceException(
                    "Role is required.");
        }

        String normalized = role.trim().toUpperCase();

        if (!normalized.equals("STUDENT")
                && !normalized.equals("TEACHER")
                && !normalized.equals("ADMIN")
                && !normalized.equals("HOD")
                && !normalized.equals("NONTEACHING")) {

            throw new InvalidAttendanceException(
                    "Invalid role.");
        }

        return normalized;
    }


    private String resolveId(String id) {

        if (id == null || id.isBlank()) {
            throw new InvalidAttendanceException(
                    "User ID is required.");
        }

        return id.trim();
    }


    private AttendanceResponseDto mapToResponse(Attendance attendance) {

        String role = attendance.getRole();
        String id = attendance.getId();

        int presentDayCount = 0;

        if (id != null && role != null) {

            List<Attendance> records =
                    repo.findByRoleAndId(role, id);

            presentDayCount = (int) records.stream()
                    .filter(record ->
                            "PRESENT".equalsIgnoreCase(record.getStatus()))
                    .filter(record -> record.getDate() != null)
                    .map(Attendance::getDate)
                    .distinct()
                    .count();
        }

        AttendanceResponseDto response =
                new AttendanceResponseDto();

        response.setId(id);
        response.setDate(attendance.getDate());
        response.setClockInTime(attendance.getClockInTime());
        response.setClockOutTime(attendance.getClockOutTime());
        response.setStatus(attendance.getStatus());
        response.setPresentDayCount(presentDayCount);

        return response;
    }
}
