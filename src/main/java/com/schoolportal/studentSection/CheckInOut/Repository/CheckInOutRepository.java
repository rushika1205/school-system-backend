
package com.schoolportal.studentSection.CheckInOut.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.schoolportal.studentSection.CheckInOut.Entity.CheckInOut;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CheckInOutRepository
        extends MongoRepository<CheckInOut, String> {

    List<CheckInOut> findByEmail(String email);

    Optional<CheckInOut> findByEmailAndDate(
            String email, LocalDate date);
}
