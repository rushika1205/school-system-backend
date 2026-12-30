package com.schoolportal.User.StaffRegistraion;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface NonTeachingRepository
        extends MongoRepository<NonTeaching, String> {

    Optional<NonTeaching> findByEmail(String email);

    boolean existsByEmail(String email);
}
