package com.schoolportal.User.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PendingUserResponse {

    private String id;
    private String name;
    private String email;
    private String role;
    private String accountStatus;
}