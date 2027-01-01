package com.schoolportal.studentSection.student.dto;

public record StudentResponseDto(
        String id,
        String name,
        String className,
        String email
) {
}
