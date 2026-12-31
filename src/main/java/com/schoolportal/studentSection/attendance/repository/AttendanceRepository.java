package com.schoolportal.studentSection.attendance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.schoolportal.studentSection.attendance.entity.Attendance;

public interface AttendanceRepository
        extends MongoRepository<Attendance, String> {

    List<Attendance> findByStudentId(String studentId);

    Optional<Attendance> findByStudentIdAndDate(
            String studentId, LocalDate date);

    List<Attendance> findByRoleAndPersonId(
            String role, String personId);

    Optional<Attendance> findByRoleAndPersonIdAndDate(
            String role, String personId, LocalDate date);
}