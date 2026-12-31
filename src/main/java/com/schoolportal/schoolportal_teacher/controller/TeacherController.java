package com.schoolportal.schoolportal_teacher.controller;

import com.schoolportal.schoolportal_teacher.dto.RolePermissionDto;
import com.schoolportal.schoolportal_teacher.dto.StaffRequestDto;
import com.schoolportal.schoolportal_teacher.dto.TeacherProfilePatchDto;
import com.schoolportal.schoolportal_teacher.dto.TeacherRequestDto;
import com.schoolportal.schoolportal_teacher.dto.TeacherResponseDto;
import com.schoolportal.schoolportal_teacher.entity.Permission;
import com.schoolportal.schoolportal_teacher.entity.TeacherRole;
import com.schoolportal.schoolportal_teacher.service.RolePermissionService;
import com.schoolportal.schoolportal_teacher.service.TeacherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
public class TeacherController {

    private final TeacherService teacherService;
    private final RolePermissionService rolePermissionService;

    @PostMapping({"", "/teaching"})
    public ResponseEntity<TeacherResponseDto> createTeachingStaff(
            @Valid @RequestBody StaffRequestDto request) {
        return new ResponseEntity<>(teacherService.createTeachingStaff(request), HttpStatus.CREATED);
    }

    @PostMapping("/non-teaching")
    public ResponseEntity<TeacherResponseDto> createNonTeachingStaff(
            @Valid @RequestBody StaffRequestDto request) {
        return new ResponseEntity<>(teacherService.createNonTeachingStaff(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<TeacherResponseDto>> getAllTeachers() {
        return ResponseEntity.ok(teacherService.getAllTeachers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TeacherResponseDto> getTeacherById(@PathVariable String id) {
        return ResponseEntity.ok(teacherService.getTeacherById(id));
    }

    @GetMapping("/role/{role}")
    public ResponseEntity<List<TeacherResponseDto>> getTeachersByRole(@PathVariable TeacherRole role) {
        return ResponseEntity.ok(teacherService.getTeachersByRole(role));
    }

    @GetMapping("/role/{role}/permissions")
    public ResponseEntity<RolePermissionDto> getPermissionsByRole(@PathVariable TeacherRole role) {
        return ResponseEntity.ok(
                new RolePermissionDto(role, rolePermissionService.getPermissionsByRole(role))
        );
    }

    @GetMapping("/role/{role}/permissions/check")
    public ResponseEntity<Map<String, Object>> checkPermission(
            @PathVariable TeacherRole role,
            @RequestParam Permission permission) {
        return ResponseEntity.ok(Map.of(
                "role", role,
                "permission", permission,
                "allowed", rolePermissionService.hasPermission(role, permission)
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TeacherResponseDto> updateTeacher(
            @PathVariable String id,
            @Valid @RequestBody TeacherRequestDto request) {
        return ResponseEntity.ok(teacherService.updateTeacher(id, request));
    }

    @PatchMapping("/{id}/profile")
    public ResponseEntity<TeacherResponseDto> patchOwnProfile(
            @PathVariable String id,
            @RequestParam("email") String currentEmail,
            @Valid @RequestBody TeacherProfilePatchDto request) {
        return ResponseEntity.ok(teacherService.patchOwnProfile(id, currentEmail, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable String id) {
        teacherService.deleteTeacher(id);
        return ResponseEntity.noContent().build();
    }
}