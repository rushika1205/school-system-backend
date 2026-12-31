package com.schoolportal.User.StaffRegistraion;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface NonTeachingRepository
        extends MongoRepository<NonTeaching, String> {

    Optional<NonTeaching> findByEmail(String email);
    List<NonTeaching> findByAccountStatus(String accountStatus);
    boolean existsByEmail(String email);
}
