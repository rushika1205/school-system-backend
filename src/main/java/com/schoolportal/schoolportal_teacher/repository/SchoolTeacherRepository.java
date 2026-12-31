package com.schoolportal.schoolportal_teacher.repository;

import com.schoolportal.schoolportal_teacher.entity.Teacher;
import com.schoolportal.schoolportal_teacher.entity.TeacherRole;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SchoolTeacherRepository extends MongoRepository<Teacher, String> {

    List<Teacher> findByRole(TeacherRole role);

    Optional<Teacher> findByEmail(String email);

    boolean existsByEmail(String email);
}