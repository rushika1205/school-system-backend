package com.schoolportal.User.Password;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface passWordResetRepository
        extends MongoRepository<PassWordResetToken, String> {

    void deleteByEmail(String email);

}