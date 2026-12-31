
package com.schoolportal.User.StaffRegistraion;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository
        extends MongoRepository<Teacher, String> {

    boolean existsByEmail(String email);
    List<Teacher> findByAccountStatus(String accountStatus);
    Optional<Teacher> findByEmail(String email);

    boolean existsByEmpId(String empId);
}
