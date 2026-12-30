
package com.schoolportal.User.Controller;

import com.schoolportal.User.DTO.*;
import com.schoolportal.User.Enum.Role;
import com.schoolportal.User.Password.PassWordReset;
import com.schoolportal.User.Service.AuthService;

import jakarta.validation.Valid;
import com.schoolportal.User.DTO.CommonRegistrationRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(
            @RequestParam String email) {

        return ResponseEntity.ok(
                authService.sendRegistrationOtp(email));
    }


    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(
            @RequestBody OtpRequest request) {

        return ResponseEntity.ok(
                authService.verifyCommonOtp(request)
        );
    }

    @PostMapping("/register")
    public Map<String, String> register(
            @RequestBody CommonRegistrationRequest request) {

        return authService.register(request);
    }



    @PostMapping("/login")
    public Map<String, String> login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @RequestParam String email) {

        return ResponseEntity.ok(
                authService.forgotPassword(email)
        );
    }


    @PostMapping("/verify-reset-otp")
    public ResponseEntity<String> verifyResetOtp(
            @RequestBody OtpRequest request) {

        return ResponseEntity.ok(
                authService.verifyResetOtp(request)
        );
    }


    @PutMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody PassWordReset request) {

        return ResponseEntity.ok(
                authService.resetPassword(
                        request.getEmail(),
                        request.getNewPassword()
                )
        );
    }


    @PutMapping("/update-user/{id}")
    public ResponseEntity<String> updateUser(
            @PathVariable String id,
            @RequestBody RegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateUser(id, request)
        );
    }


    @PostMapping("/admin-login")
    public ResponseEntity<String> adminLogin(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.adminLogin(request)
        );
    }



    @PutMapping("/update-admin/{id}")
    public ResponseEntity<String> updateAdmin(
            @PathVariable String id,
            @RequestBody AdminRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateAdmin(id, request)
        );
    }

    @PutMapping("/update-teacher/{id}")
    public ResponseEntity<String> updateTeacher(
            @PathVariable String id,
            @RequestBody TeacherRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateTeacher(id, request)
        );
    }

    @GetMapping("/users")
    public ResponseEntity<List<Object>> getAllUsers() {

        return ResponseEntity.ok(
                authService.getAllUsers()
        );
    }


    @GetMapping("/users/{id}")
    public ResponseEntity<Object> getUserById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                authService.getUserById(id)
        );
    }


    @GetMapping("/role/{role}")
    public List<Object> getUsersByRole(@PathVariable String role) {

        Role selectedRole;

        try {
            selectedRole = Role.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid role: " + role);
        }

        return authService.getUsersByRole(selectedRole);
    }

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable String id) {

        String message = authService.deleteUserById(id);

        return ResponseEntity.ok(
                Map.of("message", message)
        );
    }

}