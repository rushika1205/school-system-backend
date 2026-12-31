package com.schoolportal.schoolportal_teacher.dto;

import com.schoolportal.schoolportal_teacher.entity.TeacherRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TeacherRequestDto (
    @NotBlank(message="full name fill it required")
    String fullname,

    @NotBlank(message="Email is required ,fill it")
    @Email(message="Invalid email format")
    String email,

    @NotBlank(message="Phone Number is required")
    String phone,

    @NotNull(message="Role is required")
    TeacherRole role,

    //role for teaching
    String subject,
    String assignedClass,
    String division,


    //role non teaching
    String department,
    String position
) {
    public String getSubject() {
        return subject;
    }
}

