package com.schoolportal.User.Password;

import jakarta.validation.constraints.NotBlank;

public class PassWordReset {

    @NotBlank
    private String token;

    @NotBlank
    private String newPassword;

    public PassWordReset() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}