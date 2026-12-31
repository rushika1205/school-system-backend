package com.schoolportal.studentSection.CheckInOut.Entity;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "attendance")
public class CheckInOut {

    @Id
    private String id;

    private String email;

    private UserRole role;

    private LocalDate date;

    private LocalTime clockInAt;

    private LocalTime clockOutAt;

    private String status = "PENDING";


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }


    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }


    public LocalTime getClockInAt() {
        return clockInAt;
    }

    public void setClockInAt(LocalTime clockInAt) {
        this.clockInAt = clockInAt;
    }


    public LocalTime getClockOutAt() {
        return clockOutAt;
    }

    public void setClockOutAt(LocalTime clockOutAt) {
        this.clockOutAt = clockOutAt;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
