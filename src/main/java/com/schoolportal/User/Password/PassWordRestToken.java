package com.schoolportal.User.Password;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface PassWordRestToken
        extends MongoRepository<PassWordResetToken, String> {

    Optional<PassWordResetToken> findByHashToken(String hashToken);

    void deleteByEmail(String email);
}
