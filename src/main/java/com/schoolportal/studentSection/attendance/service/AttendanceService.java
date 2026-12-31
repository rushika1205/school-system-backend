package com.schoolportal.studentSection.attendance.service;

import java.util.List;

import com.schoolportal.studentSection.attendance.dto.AttendanceRequestDto;
import com.schoolportal.studentSection.attendance.dto.AttendanceResponseDto;
import com.schoolportal.studentSection.attendance.dto.ClockInOutRequestDto;

public interface AttendanceService {

    AttendanceResponseDto markAttendance(AttendanceRequestDto request);

    AttendanceResponseDto clockIn(ClockInOutRequestDto request);

    AttendanceResponseDto clockOut(ClockInOutRequestDto request);

    List<AttendanceResponseDto> getByStudent(String studentId);

    List<AttendanceResponseDto> getByRoleAndPerson(
            String role, String personId);
}