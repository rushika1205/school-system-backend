package com.School.schoolportal_teacher.dto;

import com.School.schoolportal_teacher.entity.Permission;
import com.School.schoolportal_teacher.entity.TeacherRole;

import java.util.Set;

public record RolePermissionDto(
        TeacherRole role,
        Set<Permission> permissions
) {}