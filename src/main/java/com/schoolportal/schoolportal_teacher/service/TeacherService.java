package com.schoolportal.schoolportal_teacher.service;
import com.schoolportal.schoolportal_teacher.dto.TeacherRequestDto;
import com.schoolportal.schoolportal_teacher.dto.StaffRequestDto;
import com.schoolportal.schoolportal_teacher.dto.TeacherProfilePatchDto;
import com.schoolportal.schoolportal_teacher.dto.TeacherResponseDto;
import com.schoolportal.schoolportal_teacher.entity.TeacherRole;

import java.util.List;

public interface TeacherService {
    TeacherResponseDto createTeacher(TeacherRequestDto request);
    TeacherResponseDto createTeachingStaff(StaffRequestDto request);
    TeacherResponseDto createNonTeachingStaff(StaffRequestDto request);
    List<TeacherResponseDto>getAllTeachers();
    TeacherResponseDto getTeacherById(String id);
    List<TeacherResponseDto> getTeachersByRole(TeacherRole role);
    TeacherResponseDto updateTeacher(String id,TeacherRequestDto request);
    TeacherResponseDto patchOwnProfile(String id, String currentEmail, TeacherProfilePatchDto request);
    void deleteTeacher(String id);
    
}
