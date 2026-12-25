package com.School.schoolportal_teacher.dto;

import com.School.schoolportal_teacher.entity.Permission;
import com.School.schoolportal_teacher.entity.TeacherRole;

import java.util.Set;

public record TeacherResponseDto(
        String id,
        String fullName,
        String email,
        String phone,
        TeacherRole role,
        Set<Permission> permissions,
        String subject,
        String assignedClass,
        String division,
        String department,
        String position
) {}