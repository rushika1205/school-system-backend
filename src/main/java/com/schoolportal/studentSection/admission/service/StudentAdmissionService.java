package com.schoolportal.studentSection.admission.service;

import com.schoolportal.studentSection.admission.dto.StudentAdmissionRequest;
import com.schoolportal.studentSection.admission.dto.StudentAdmissionResponse;
import com.schoolportal.studentSection.admission.entity.AdmissionStatus;

import java.util.List;

public interface StudentAdmissionService {

    StudentAdmissionResponse createAdmission(StudentAdmissionRequest request);

    List<StudentAdmissionResponse> getAllAdmissions();

    StudentAdmissionResponse getAdmissionById(String id);

    List<StudentAdmissionResponse> getAdmissionsByStandard(Integer standard);

    StudentAdmissionResponse updateAdmission(String id, StudentAdmissionRequest request);

    StudentAdmissionResponse updateStatus(String id, AdmissionStatus status);

    void deleteAdmission(String id);
}
