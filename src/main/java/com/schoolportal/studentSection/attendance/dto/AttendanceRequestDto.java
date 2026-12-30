package com.schoolportal.studentSection.attendance.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
public class AttendanceRequestDto {

    private String studentId;
    private String personId;
    private String email;
    private String role;

    @NotNull(message = "Date is required")
    private LocalDate date;

    private String status;

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getPersonId() { return personId; }
    public void setPersonId(String personId) { this.personId = personId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
