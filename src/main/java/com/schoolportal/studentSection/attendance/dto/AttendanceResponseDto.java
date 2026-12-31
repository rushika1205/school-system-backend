package com.schoolportal.studentSection.attendance.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceResponseDto {

    private String id;
    private String studentId;
    private String personId;
    private String role;
    private String email;
    private LocalDate date;
    private String status;
    private LocalDateTime clockInTime;
    private LocalDateTime clockOutTime;
    private long workedMinutes;
    private double workedHours;
    private boolean late;
    private int presentDayCount;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getPersonId() {
        return personId;
    }

    public void setPersonId(String personId) {
        this.personId = personId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getClockInTime() {
        return clockInTime;
    }

    public void setClockInTime(LocalDateTime clockInTime) {
        this.clockInTime = clockInTime;
    }

    public LocalDateTime getClockOutTime() {
        return clockOutTime;
    }

    public void setClockOutTime(LocalDateTime clockOutTime) {
        this.clockOutTime = clockOutTime;
    }

    public long getWorkedMinutes() {
        return workedMinutes;
    }

    public void setWorkedMinutes(long workedMinutes) {
        this.workedMinutes = workedMinutes;
    }

    public double getWorkedHours() {
        return workedHours;
    }

    public void setWorkedHours(double workedHours) {
        this.workedHours = workedHours;
    }

    public boolean isLate() {
        return late;
    }

    public void setLate(boolean late) {
        this.late = late;
    }

    public int getPresentDayCount() {
        return presentDayCount;
    }

    public void setPresentDayCount(int presentDayCount) {
        this.presentDayCount = presentDayCount;
    }
}