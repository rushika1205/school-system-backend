package com.schoolportal.schoolportal_teacher.service;

import com.schoolportal.schoolportal_teacher.dto.TeacherProfilePatchDto;
import com.schoolportal.schoolportal_teacher.dto.StaffRequestDto;
import com.schoolportal.schoolportal_teacher.dto.TeacherResponseDto;
import com.schoolportal.schoolportal_teacher.entity.Teacher;
import com.schoolportal.schoolportal_teacher.entity.TeacherRole;
import com.schoolportal.schoolportal_teacher.exception.DuplicateResourceException;
import com.schoolportal.schoolportal_teacher.exception.ResourceNotFoundException;
import com.schoolportal.schoolportal_teacher.repository.SchoolTeacherRepository;
import com.schoolportal.schoolportal_teacher.dto.TeacherRequestDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherServiceImpl implements TeacherService {

    private final SchoolTeacherRepository teacherRepository;
    private final RolePermissionService rolePermissionService;

    @Override
    public TeacherResponseDto createTeacher(TeacherRequestDto request) {
        if (teacherRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Teacher with email already exists: " + request.email());
        }
        validateRoleFields(request);

        Teacher teacher = new Teacher();
        mapRequestToEntity(request, teacher);

        return mapEntityToResponse(teacherRepository.save(teacher));
    }

    @Override
    public TeacherResponseDto createTeachingStaff(StaffRequestDto request) {
        return createStaff(request, TeacherRole.TEACHING);
    }

    @Override
    public TeacherResponseDto createNonTeachingStaff(StaffRequestDto request) {
        return createStaff(request, TeacherRole.NON_TEACHING);
    }

    @Override
    public List<TeacherResponseDto> getAllTeachers() {
        return teacherRepository.findAll()
                .stream()
                .map(this::mapEntityToResponse)
                .toList();
    }

    @Override
    public TeacherResponseDto getTeacherById(String id) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));
        return mapEntityToResponse(teacher);
    }

    @Override
    public List<TeacherResponseDto> getTeachersByRole(TeacherRole role) {
        return teacherRepository.findByRole(role)
                .stream()
                .map(this::mapEntityToResponse)
                .toList();
    }

    @Override
    public TeacherResponseDto updateTeacher(String id, TeacherRequestDto request) {
        Teacher existing = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));

        if (!existing.getEmail().equalsIgnoreCase(request.email())
                && teacherRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already in uses: " + request.email());
        }

        validateRoleFields(request);
        mapRequestToEntity(request, existing);

        return mapEntityToResponse(teacherRepository.save(existing));
    }

    @Override
    public TeacherResponseDto patchOwnProfile(
            String id,
            String currentEmail,
            TeacherProfilePatchDto request) {
        Teacher existing = teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + id));

        if (!existing.getEmail().equalsIgnoreCase(currentEmail)) {
            throw new ResourceNotFoundException("Teacher not found for the supplied id and email");
        }

        if (request.email() != null
                && !existing.getEmail().equalsIgnoreCase(request.email())
                && teacherRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email already in use: " + request.email());
        }

        applyProfilePatch(existing, request);
        return mapEntityToResponse(teacherRepository.save(existing));
    }

    @Override
    public void deleteTeacher(String id) {
        if (!teacherRepository.existsById(id)) {
            throw new ResourceNotFoundException("Teacher not found with id: " + id);
        }
        teacherRepository.deleteById(id);
    }

    private void validateRoleFields(TeacherRequestDto request) {
        if (request.role() == TeacherRole.TEACHING) {
            if (request.subject() == null || request.subject().isBlank()) {
                throw new IllegalArgumentException("Subject is required for TEACHING role");
            }
        } else if (request.role() == TeacherRole.NON_TEACHING) {
            if (request.department() == null || request.department().isBlank()) {
                throw new IllegalArgumentException("Department is required for NON_TEACHING role");
            }
        }
    }

        private TeacherResponseDto createStaff(StaffRequestDto request, TeacherRole role) {
            if (teacherRepository.existsByEmail(request.email())) {
                throw new DuplicateResourceException("Teacher with email already exists: " + request.email());
            }

            validateStaffRoleFields(request, role);

            Teacher teacher = new Teacher();
            mapStaffRequestToEntity(request, role, teacher);

            return mapEntityToResponse(teacherRepository.save(teacher));
        }

        private void validateStaffRoleFields(StaffRequestDto request, TeacherRole role) {
            if (role == TeacherRole.TEACHING
                    && (request.subject() == null || request.subject().isBlank())) {
                throw new IllegalArgumentException("Subject is required for TEACHING role");
            }
            if (role == TeacherRole.NON_TEACHING
                    && (request.department() == null || request.department().isBlank())) {
                throw new IllegalArgumentException("Department is required for NON_TEACHING role");
            }
        }

        private void mapStaffRequestToEntity(
                StaffRequestDto request,
                TeacherRole role,
                Teacher teacher) {
            teacher.setName(request.name());
            teacher.setEmail(request.email());
            teacher.setPhone(request.phone());
            teacher.setRole(role);
            teacher.setPermissions(rolePermissionService.getPermissionsByRole(role));

            if (role == TeacherRole.TEACHING) {
                teacher.setSubjects(request.subject());
                teacher.setAssignedClass(request.assignedClass());
                teacher.setDivision(request.division());
                teacher.setDepartment(null);
                teacher.setPosition(null);
            } else {
                teacher.setDepartment(request.department());
                teacher.setPosition(request.position());
                teacher.setSubjects(null);
                teacher.setAssignedClass(null);
                teacher.setDivision(null);
            }
        }

    private void mapRequestToEntity(TeacherRequestDto request, Teacher teacher) {
        teacher.setName(request.fullname());
        teacher.setEmail(request.email());
        teacher.setPhone(request.phone());
        teacher.setRole(request.role());
        teacher.setPermissions(rolePermissionService.getPermissionsByRole(request.role()));

        if (request.role() == TeacherRole.TEACHING) {
            teacher.setSubjects(request.subject());
            teacher.setAssignedClass(request.assignedClass());
            teacher.setDivision(request.division());
            teacher.setDepartment(null);
            teacher.setPosition(null);
        } else {
            teacher.setDepartment(request.department());
            teacher.setPosition(request.position());

            teacher.setDivision(null);
        }
    }

    private void applyProfilePatch(Teacher teacher, TeacherProfilePatchDto request) {
        if (request.name() != null) {
            teacher.setName(request.name());
        }
        if (request.email() != null) {
            teacher.setEmail(request.email());
        }
        if (request.phone() != null) {
            teacher.setPhone(request.phone());
        }

        TeacherRole effectiveRole = request.role() != null ? request.role() : teacher.getRole();
        if (request.role() != null && request.role() != teacher.getRole()) {
            teacher.setRole(effectiveRole);
            teacher.setPermissions(rolePermissionService.getPermissionsByRole(effectiveRole));
        }

        if (effectiveRole == TeacherRole.TEACHING) {
            if (request.subject() != null) {
                teacher.setSubjects(request.subject());
            }
            if (request.assignedClass() != null) {
                teacher.setAssignedClass(request.assignedClass());
            }
            if (request.division() != null) {
                teacher.setDivision(request.division());
            }
            if (teacher.getSubjects() == null || teacher.getSubjects().isBlank()) {
                throw new IllegalArgumentException("Subject is required for TEACHING role");
            }
            teacher.setDepartment(null);
            teacher.setPosition(null);
        } else {
            if (request.department() != null) {
                teacher.setDepartment(request.department());
            }
            if (request.position() != null) {
                teacher.setPosition(request.position());
            }
            if (teacher.getDepartment() == null || teacher.getDepartment().isBlank()) {
                throw new IllegalArgumentException("Department is required for NON_TEACHING role");
            }
            teacher.setSubjects(null);
            teacher.setAssignedClass(null);
            teacher.setDivision(null);
        }
    }

    private TeacherResponseDto mapEntityToResponse(Teacher teacher) {
        return new TeacherResponseDto(
                teacher.getId(),
                teacher.getName(),
                teacher.getEmail(),
                teacher.getPhone(),
                teacher.getRole(),
                teacher.getPermissions(),
                teacher.getSubjects(),
                teacher.getAssignedClass(),
                teacher.getDivision(),
                teacher.getDepartment(),
                teacher.getPosition()
        );

    }
    }
