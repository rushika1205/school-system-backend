package com.School.schoolportal_teacher.repository;

import com.School.schoolportal_teacher.entity.Teacher;
import com.School.schoolportal_teacher.entity.TeacherRole;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.School.schoolportal_teacher.repository.TeacherRepository;

import java.util.List;
import java.util.Optional;

public interface TeacherRepository extends MongoRepository<Teacher, String> {

    List<Teacher> findByRole(TeacherRole role);

    Optional<Teacher> findByEmail(String email);

    boolean existsByEmail(String email);
}