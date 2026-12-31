package com.schoolportal.User.DTO;


public class AuthResponse {

    private String message;

    private String token;
    private String email;
    private String role;
    private String id;

    public AuthResponse() {}

    public AuthResponse(String message, String token,
                        String email, String role,String id) {
        this.message = message;
        this.token = token;
        this.email = email;
        this.role = role;
        this.id=id;
    }

    public String getMessage() { return message; }
    public String getToken() { return token; }

    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getId(){return id;}
}
