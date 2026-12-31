package com.schoolportal.studentSection.leave.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.schoolportal.studentSection.leave.leave;
import com.schoolportal.studentSection.CheckInOut.Entity.UserRole;

    public interface leaverepo extends MongoRepository<leave, String> {


        List<leave> findByEmail(String email);

        List<leave> findByApproverRolesContaining(UserRole role);

        List<leave> findByApproverRolesContainingAndStatus(UserRole role, String status);

}
