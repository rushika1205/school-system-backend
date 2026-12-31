
package com.schoolportal.studentSection.leave;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import com.schoolportal.studentSection.CheckInOut.Entity.UserRole;

@Document(collection = "leaves")
public class leave {

    @Id
    private String id;

    private String name;
    private String email;
    private UserRole applicantRole;

    private LocalDate fromDate;
    private LocalDate toDate;

    private String reason;

    private List<UserRole> approverRoles;

    private String status = "PENDING";


    public leave() {
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRole getApplicantRole() {
        return applicantRole;
    }

    public void setApplicantRole(UserRole applicantRole) {
        this.applicantRole = applicantRole;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public void setFromDate(LocalDate fromDate) {
        this.fromDate = fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public void setToDate(LocalDate toDate) {
        this.toDate = toDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<UserRole> getApproverRoles() {
        return approverRoles;
    }

    public void setApproverRoles(List<UserRole> approverRoles) {
        this.approverRoles = approverRoles;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
