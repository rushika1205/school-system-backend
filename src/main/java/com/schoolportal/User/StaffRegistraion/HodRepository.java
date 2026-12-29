package com.schoolportal.User.StaffRegistraion;


import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface HodRepository extends MongoRepository<Hod, String> {

    Optional<Hod> findByEmail(String email);

    boolean existsByEmail(String email);
}
