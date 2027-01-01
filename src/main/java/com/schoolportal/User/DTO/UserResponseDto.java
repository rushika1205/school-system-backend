package com.schoolportal.User.DTO;

import lombok.Data;
import java.time.LocalDate;

@Data
public class UserResponseDto {

    private String id;
    private String fullName;
    private String userName;
    private String email;
    private String mobileNo;
    private String gender;
    private String role;
    private String department;
    private String qualification;
    private String position;
    private String std;
    private String address;
    private String parentNo;
    private LocalDate birthDate;
    private String empId;
    private String accountStatus;
    private boolean emailVerified;
}