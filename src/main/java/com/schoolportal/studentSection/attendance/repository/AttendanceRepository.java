
package com.schoolportal.studentSection.attendance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.schoolportal.studentSection.attendance.entity.Attendance;

@Repository
public interface AttendanceRepository
        extends MongoRepository<Attendance, String> {

    Optional<Attendance> findByRoleAndIdAndDate(
            String role,
            String id,
            LocalDate date
    );

    List<Attendance> findByRoleAndId(
            String role,
            String id
    );

    List<Attendance> findByRole(String role);

    List<Attendance> findByDate(LocalDate date);
}
