
package com.schoolportal.User.Login;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface EmailOtpRepository
        extends MongoRepository<EmailOTP, String> {

    void deleteByEmailAndPurpose(
            String email,
            String purpose
    );

    Optional<EmailOTP>
    findFirstByEmailAndPurposeOrderByExpiryTimeDesc(
            String email,
            String purpose
    );
}