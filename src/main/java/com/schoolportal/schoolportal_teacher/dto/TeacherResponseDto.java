package com.schoolportal.schoolportal_teacher.dto;

import com.schoolportal.schoolportal_teacher.entity.Permission;
import com.schoolportal.schoolportal_teacher.entity.TeacherRole;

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