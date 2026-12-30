
package com.schoolportal.studentSection.exam.repository;

import com.schoolportal.studentSection.exam.Exam.Exam;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExamRepository extends MongoRepository<Exam, String> {

}
