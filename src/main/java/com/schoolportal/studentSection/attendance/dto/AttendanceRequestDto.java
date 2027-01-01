
package com.schoolportal.studentSection.attendance.dto;

import java.time.LocalDate;

import lombok.Data;

@Data
public class AttendanceRequestDto {

    private String id;
    private LocalDate date;
    private String status;
}
