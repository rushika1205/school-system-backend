package com.schoolportal.studentSection.student.dto;

public record StudentRequestDto(
        String name,
        String className,
        String email
) {
}