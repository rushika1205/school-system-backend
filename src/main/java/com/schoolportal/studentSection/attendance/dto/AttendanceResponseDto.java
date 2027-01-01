
package com.schoolportal.studentSection.attendance.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceResponseDto {

    private String id;
    private LocalDate date;
    private LocalDateTime clockInTime;
    private LocalDateTime clockOutTime;
    private String status;
    private int presentDayCount;

    public AttendanceResponseDto() {
    }

    public AttendanceResponseDto(
            String id,
            LocalDate date,
            LocalDateTime clockInTime,
            LocalDateTime clockOutTime,
            String status,
            int presentDayCount) {

        this.id = id;
        this.date = date;
        this.clockInTime = clockInTime;
        this.clockOutTime = clockOutTime;
        this.status = status;
        this.presentDayCount = presentDayCount;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPresentDayCount() {
        return presentDayCount;
    }

    public void setPresentDayCount(int presentDayCount) {
        this.presentDayCount = presentDayCount;
    }
}
