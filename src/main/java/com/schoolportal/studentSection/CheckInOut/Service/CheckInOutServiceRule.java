
package com.schoolportal.studentSection.CheckInOut.Service;

import com.schoolportal.studentSection.CheckInOut.Entity.CheckInOut;
import com.schoolportal.studentSection.CheckInOut.Repository.CheckInOutRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class CheckInOutServiceRule implements CheckInOutService {

    private final CheckInOutRepository repository;

    private static final ZoneId ZONE =
            ZoneId.of("Asia/Kolkata");

    public CheckInOutServiceRule(CheckInOutRepository repository) {
        this.repository = repository;
    }


    private void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }
    }


    @Override
    public CheckInOut clockIn(String email) {

        validateEmail(email);

        LocalDate today = LocalDate.now(ZONE);
        LocalTime now = LocalTime.now(ZONE);

        if (repository.findByEmailAndDate(email, today).isPresent()) {
            throw new IllegalStateException(
                    "Already clocked in today."
            );
        }

        CheckInOut attendance = new CheckInOut();

        attendance.setEmail(email);
        attendance.setDate(today);
        attendance.setClockInAt(now);
        attendance.setStatus("PENDING");

        return repository.save(attendance);
    }


    @Override
    public CheckInOut clockOut(String email) {

        validateEmail(email);

        LocalDate today = LocalDate.now(ZONE);

        CheckInOut attendance = repository
                .findByEmailAndDate(email, today)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Please clock in first."
                        )
                );


        if (attendance.getClockOutAt() != null) {
            throw new IllegalStateException(
                    "Already clocked out today."
            );
        }

        LocalTime now = LocalTime.now(ZONE);

        attendance.setClockOutAt(now);

        return repository.save(attendance);
    }


    @Override
    public List<CheckInOut> getAttendanceHistory(String email) {

        validateEmail(email);

        return repository.findByEmail(email);
    }
}
