package com.schoolportal.studentSection.fee.repository;

import java.util.Optional;

import com.schoolportal.studentSection.fee.entityStructure.FeeStructure;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeeStructureRepository extends MongoRepository<FeeStructure, String> {
    Optional<FeeStructure> findByStandard(Integer standard);
}
