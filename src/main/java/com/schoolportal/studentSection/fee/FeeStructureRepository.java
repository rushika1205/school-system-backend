package com.schoolportal.studentSection.fee;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface FeeStructureRepository extends MongoRepository<FeeStructure, String> {
    Optional<FeeStructure> findByStandard(Integer standard);
}
