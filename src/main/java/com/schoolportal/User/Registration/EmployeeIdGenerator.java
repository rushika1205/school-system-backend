package com.schoolportal.User.Registration;

import org.springframework.stereotype.Component;

@Component
public class EmployeeIdGenerator {

    public String generateHodId(long count) {
        return String.format("HOD%03d", count + 1);
    }

    public String generateTeacherId(long count) {
        return String.format("TCH%03d", count + 1);
    }

    public String generateNonTeachingId(long count) {
        return String.format("NT%03d", count + 1);
    }
}
