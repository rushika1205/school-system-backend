package com.schoolportal.studentSection.leave.dto;

import java.time.LocalDate;
import com.schoolportal.studentSection.CheckInOut.Entity.UserRole;

public class leaverequest {

        private String name;
        private String email;
        private UserRole applicantRole;

        private LocalDate fromDate;
        private LocalDate toDate;

        private String reason;

        public  leaverequest() {}

        public String getName()


        {
            return name;
        }

        public void setName(String name)

        {
            this.name = name;
        }

        public String getEmail()

        {
            return email;
        }

        public void setEmail(String email)

        {
            this.email = email;
        }

        public UserRole getApplicantRole()

        {
            return applicantRole;
        }

        public void setApplicantRole(UserRole applicantRole)

        {
            this.applicantRole = applicantRole;
        }

        public LocalDate getFromDate()

        {
            return fromDate;
        }

        public void setFromDate(LocalDate fromDate)

        {
            this.fromDate = fromDate;
        }

        public LocalDate getToDate()


        {
            return toDate;
        }

        public void setToDate(LocalDate toDate)
        {
            this.toDate = toDate;
        }

        public String getReason()

        {
            return reason;
        }

        public void setReason(String reason)

        {
            this.reason = reason;
        }

}
