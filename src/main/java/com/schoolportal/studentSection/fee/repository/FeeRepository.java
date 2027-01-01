package com.schoolportal.studentSection.fee.repository;

import java.util.List;

import com.schoolportal.studentSection.fee.entity.Fee;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeeRepository extends MongoRepository<Fee, String> {
    List<Fee> findByStudentId(String studentId);
}
