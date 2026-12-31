package com.schoolportal.schoolportal_teacher.dto;

import com.schoolportal.schoolportal_teacher.entity.TeacherRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;

public record TeacherProfilePatchDto(
        @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
        String name,

        @Email(message = "Invalid email format")
        String email,

        @Pattern(regexp = ".*\\S.*", message = "Phone number must not be blank")
        String phone,

        TeacherRole role,

        String subject,
        String assignedClass,
        String division,
        String department,
        String position
) {
}
