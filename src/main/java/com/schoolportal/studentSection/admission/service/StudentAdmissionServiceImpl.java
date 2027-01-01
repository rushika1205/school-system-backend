package com.schoolportal.studentSection.admission.service;


import com.schoolportal.studentSection.admission.dto.StudentAdmissionRequest;
import com.schoolportal.studentSection.admission.dto.StudentAdmissionResponse;
import com.schoolportal.studentSection.admission.entity.AdmissionStatus;
import com.schoolportal.studentSection.admission.entity.StudentAdmission;
import com.schoolportal.studentSection.admission.exception.InvalidAdmissionException;
import com.schoolportal.studentSection.admission.exception.ResourceNotFoundException;
import com.schoolportal.studentSection.admission.repository.StudentAdmissionRepository;
import com.schoolportal.studentSection.fee.entity.Fee;
import com.schoolportal.studentSection.fee.repository.FeeRepository;
import com.schoolportal.studentSection.fee.entityStructure.FeeStructure;
import com.schoolportal.studentSection.fee.repository.FeeStructureRepository;



import com.schoolportal.studentSection.student.entity.Student;
import com.schoolportal.studentSection.student.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentAdmissionServiceImpl  implements StudentAdmissionService {

    private final StudentAdmissionRepository repository;
    private final StudentRepository studentRepository;
    private final FeeRepository feeRepository;
    private final FeeStructureRepository feeStructureRepository;

    @Override
    public StudentAdmissionResponse createAdmission(StudentAdmissionRequest request) {
        validateStandard(request.getStandard());

        if (repository.existsByEmailAndAcademicYear(request.getEmail(), request.getAcademicYear())) {
            throw new InvalidAdmissionException(
                    "An admission form for email " + request.getEmail() +
                    " already exists for academic year " + request.getAcademicYear()
            );
        }

        FeeStructure feeStructure = feeStructureRepository.findByStandard(request.getStandard())
                .orElseThrow(() -> new InvalidAdmissionException(
                        "Fee structure is not set for standard " + request.getStandard()));

        StudentAdmission student = new StudentAdmission();
        copyRequestToEntity(request, student);
        student.setStatus(AdmissionStatus.PENDING);
        student.setAppliedAt(LocalDateTime.now());

        StudentAdmission saved = repository.save(student);

      Student studentRecord = new Student();
        studentRecord.setName(request.getStudentName());
        studentRecord.setClassName(String.valueOf(request.getStandard()));
        studentRecord.setEmail(request.getEmail());
        Student savedStudent = studentRepository.save(studentRecord);

        Fee fee = new Fee();
        fee.setStudentId(savedStudent.getId());
        fee.setStandard(request.getStandard());
        fee.setAcademicYear(request.getAcademicYear());
        fee.setTuitionFee(feeStructure.getTuitionFee());
        fee.setGymFee(feeStructure.getGymFee());
        fee.setAnnualFee(feeStructure.getAnnualFee());
        fee.calculateTotal();
        fee.setPaidAmount(0);
        feeRepository.save(fee);

        return toResponse(saved);
    }

    @Override
    public List<StudentAdmissionResponse> getAllAdmissions() {
        List<StudentAdmission> list = repository.findAll();
        List<StudentAdmissionResponse> responses = new ArrayList<>();
        for (StudentAdmission student : list) {
            responses.add(toResponse(student));
        }
        return responses;
    }

    @Override
    public StudentAdmissionResponse getAdmissionById(String id) {
        StudentAdmission student = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission not found with id: " + id));
        return toResponse(student);
    }

    @Override
    public List<StudentAdmissionResponse> getAdmissionsByStandard(Integer standard) {
        validateStandard(standard);
        List<StudentAdmission> list = repository.findByStandard(standard);
        List<StudentAdmissionResponse> responses = new ArrayList<>();
        for (StudentAdmission student : list) {
            responses.add(toResponse(student));
        }
        return responses;
    }

    @Override
    public StudentAdmissionResponse updateAdmission(String id, StudentAdmissionRequest request) {
        validateStandard(request.getStandard());
        StudentAdmission existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission not found with id: " + id));

        copyRequestToEntity(request, existing);
        StudentAdmission updated = repository.save(existing);
        return toResponse(updated);
    }

    @Override
    public StudentAdmissionResponse updateStatus(String id, AdmissionStatus status) {
        StudentAdmission existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission not found with id: " + id));

        existing.setStatus(status);
        StudentAdmission updated = repository.save(existing);
        return toResponse(updated);
    }

    @Override
    public void deleteAdmission(String id) {
        StudentAdmission existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Admission not found with id: " + id));
        repository.delete(existing);
    }

    private void validateStandard(Integer standard) {
        if (standard == null || standard < 5 || standard > 12) {
            throw new InvalidAdmissionException("Standard must be between 5 and 12");
        }
    }

    private void copyRequestToEntity(StudentAdmissionRequest request, StudentAdmission entity) {
        entity.setStudentName(request.getStudentName());
        entity.setDateOfBirth(request.getDateOfBirth());
        entity.setGender(request.getGender());
        entity.setStandard(request.getStandard());
        entity.setAcademicYear(request.getAcademicYear());
        entity.setPreviousSchool(request.getPreviousSchool());
        entity.setParentName(request.getParentName());
        entity.setPhoneNumber(request.getPhoneNumber());
        entity.setEmail(request.getEmail());
        entity.setAddress(request.getAddress());
    }

    private StudentAdmissionResponse toResponse(StudentAdmission entity) {
        StudentAdmissionResponse res = new StudentAdmissionResponse();
        res.setId(entity.getId());
        res.setStudentName(entity.getStudentName());
        res.setDateOfBirth(entity.getDateOfBirth());
        res.setGender(entity.getGender());
        res.setStandard(entity.getStandard());
        res.setAcademicYear(entity.getAcademicYear());
        res.setPreviousSchool(entity.getPreviousSchool());
        res.setParentName(entity.getParentName());
        res.setPhoneNumber(entity.getPhoneNumber());
        res.setEmail(entity.getEmail());
        res.setAddress(entity.getAddress());
        res.setStatus(entity.getStatus());
        res.setAppliedAt(entity.getAppliedAt());
        return res;
    }
}

