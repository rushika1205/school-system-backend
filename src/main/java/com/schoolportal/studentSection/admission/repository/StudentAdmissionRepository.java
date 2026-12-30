package com.schoolportal.admission.repository;

import com.schoolportal.admission.entity.StudentAdmission;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentAdmissionRepository extends MongoRepository<StudentAdmission, String> {

    List<StudentAdmission> findByStandard(Integer standard);

    boolean existsByEmailAndAcademicYear(String email, String academicYear);
}
