package com.schoolportal.User.DTO;

import jakarta.validation.constraints.NotBlank;

public class ResetPasswordRequest {

    @NotBlank(message = "Email is required")
    private String email;
    @NotBlank(message="newPassword is required")
    private String newPassword;


}
