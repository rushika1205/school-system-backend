package com.schoolportal.User.Registration;

import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional;

public interface RegisterRepository
        extends MongoRepository<Registration, String> {

    boolean existsByEmail(String email);

    Optional<Registration> findByEmail(String email);

    List<Registration> findByAccountStatus(String accountStatus);
    List<Registration> findByRole(String role);
}