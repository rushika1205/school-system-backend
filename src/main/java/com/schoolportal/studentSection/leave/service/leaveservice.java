package com.schoolportal.studentSection.leave.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.schoolportal.studentSection.leave.leave;
import com.schoolportal.studentSection.leave.dto.leaverequest;
import com.schoolportal.studentSection.leave.repository.leaverepo;
import com.schoolportal.studentSection.CheckInOut.Entity.UserRole;

@Service
public class leaveservice {

    private final leaverepo leaverep;

    public leaveservice(leaverepo leaverep) {
        this.leaverep = leaverep;
    }

    // Apply for leave
    public leave applyForLeave(leaverequest request) {

        leave application = new leave();

        application.setName(request.getName());
        application.setEmail(request.getEmail());
        application.setApplicantRole(request.getApplicantRole());
        application.setFromDate(request.getFromDate());
        application.setToDate(request.getToDate());
        application.setReason(request.getReason());

        switch (request.getApplicantRole()) {

            case STUDENT:
                application.setApproverRoles(
                        List.of(UserRole.TEACHER));
                break;

            case TEACHER:
            case NONTEACHING:
                application.setApproverRoles(
                        List.of(UserRole.HOD, UserRole.ADMIN));
                break;

            case HOD:
                application.setApproverRoles(
                        List.of(UserRole.ADMIN));
                break;

            case ADMIN:
                throw new IllegalArgumentException(
                        "Admin cannot apply for leave.");
        }

        application.setStatus("PENDING");

        return leaverep.save(application);
    }

    // View leave applications assigned to an approver
    public List<leave> getPendingLeaves(UserRole role) {

        return leaverep
                .findByApproverRolesContainingAndStatus(
                        role, "PENDING");
    }

    // View leave history of a user
    public List<leave> getLeaveHistory(String email) {

        return leaverep.findByEmail(email);
    }

    // Approve or reject leave application
    public leave updateLeaveStatus(
            String id,
            UserRole approverRole,
            String newStatus) {

        leave application = leaverep.findById(id)
                .orElseThrow(() -> new RuntimeException(
                        "Leave application not found"));

        // Check whether this role is allowed to approve
        if (!application.getApproverRoles().contains(approverRole)) {
            throw new RuntimeException(
                    "You are not authorized to process this leave.");
        }

        // Prevent another approver from changing the decision
        if (!application.getStatus().equals("PENDING")) {
            throw new RuntimeException(
                    "This leave application has already been processed.");
        }

        if (!newStatus.equals("APPROVED")
                && !newStatus.equals("REJECTED")) {
            throw new IllegalArgumentException(
                    "Status must be APPROVED or REJECTED.");
        }

        application.setStatus(newStatus);

        return leaverep.save(application);
    }
}