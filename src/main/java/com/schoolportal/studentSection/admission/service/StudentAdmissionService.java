package com.schoolportal.admission.service;

import com.schoolportal.admission.dto.StudentAdmissionRequest;
import com.schoolportal.admission.dto.StudentAdmissionResponse;
import com.schoolportal.admission.entity.AdmissionStatus;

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
