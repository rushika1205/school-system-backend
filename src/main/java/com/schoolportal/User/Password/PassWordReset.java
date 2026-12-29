package com.schoolportal.User.Password;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class PassWordReset {

    @NotBlank
    @Email
    private String email;

    @NotBlank
    private String newPassword;

    public PassWordReset() {
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}