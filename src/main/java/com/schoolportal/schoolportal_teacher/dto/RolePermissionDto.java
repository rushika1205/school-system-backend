package com.schoolportal.schoolportal_teacher.dto;

import com.schoolportal.schoolportal_teacher.entity.Permission;
import com.schoolportal.schoolportal_teacher.entity.TeacherRole;

import java.util.Set;

public record RolePermissionDto(
        TeacherRole role,
        Set<Permission> permissions
) {}