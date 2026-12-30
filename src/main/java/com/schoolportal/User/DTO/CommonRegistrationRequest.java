
package com.schoolportal.User.DTO;

import com.schoolportal.User.Enum.Role;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CommonRegistrationRequest {

    private String empId;


    private String fullname;
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String mobileNo;
    private String gender;
    private Role role;


    private String std;
    private String parentNo;
    private LocalDate birthDate;
    private String address;


    private String subject;
    private Integer experience;
    private LocalDate joiningDate;
    private String qualification;


    private Integer hodExperience;
    private String department;


    private String position;

    private String adminName;
    private String mobileNumber;
}
