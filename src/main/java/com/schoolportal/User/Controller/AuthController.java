
package com.schoolportal.User.Controller;

import com.schoolportal.User.DTO.*;
import com.schoolportal.User.Enum.Role;
import com.schoolportal.User.Password.PassWordReset;
import com.schoolportal.User.Service.AuthService;

import jakarta.validation.Valid;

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
    public ResponseEntity<Map<String, String>> sendOtp(
            @RequestParam String email) {

        return ResponseEntity.ok(
                authService.sendRegistrationOtp(email)
        );
    }


    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, String>> verifyOtp(
            @RequestBody OtpRequest request) {

        return ResponseEntity.ok(
                authService.verifyCommonOtp(request)
        );
    }


    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @RequestBody CommonRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.register(request)
        );
    }


    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    @PutMapping("/approve/{id}")
    public ResponseEntity<Map<String, String>> approveUser(
            @PathVariable String id) {

        String role = authService.approveUser(id);

        return ResponseEntity.ok(
                Map.of(
                        "message", "User approved successfully",
                        "role", role,
                        "id", id
                )
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @RequestParam String email) {

        return ResponseEntity.ok(
                authService.forgotPassword(email)
        );
    }

    @PostMapping("/verify-reset-otp")
    public ResponseEntity<Map<String, String>> verifyResetOtp(
            @RequestBody OtpRequest request) {

        return ResponseEntity.ok(
                authService.verifyResetOtp(request)
        );
    }

    @PutMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody PassWordReset request) {

        return ResponseEntity.ok(
                authService.resetPassword(
                        request.getEmail(),
                        request.getNewPassword()
                )
        );
    }


    @PutMapping("/update-user/{id}")
    public ResponseEntity<Map<String, String>> updateUser(
            @PathVariable String id,
            @RequestBody RegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateUser(id, request)
        );
    }


    @GetMapping("/pending-users")
    public ResponseEntity<List<PendingUserResponse>> getPendingUsers() {

        return ResponseEntity.ok(
                authService.getPendingUsers()
        );
    }

    @GetMapping("/approved-users")
    public ResponseEntity<List<PendingUserResponse>> getApprovedUsers() {

        return ResponseEntity.ok(
                authService.getApprovedUsers()
        );
    }
    @PostMapping("/admin-login")
    public ResponseEntity<Map<String, String>> adminLogin(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.adminLogin(request)
        );
    }

    @PutMapping("/update-admin/{id}")
    public ResponseEntity<Map<String, String>> updateAdmin(
            @PathVariable String id,
            @RequestBody AdminRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateAdmin(id, request)
        );
    }


    @PutMapping("/update-teacher/{id}")
    public ResponseEntity<Map<String, String>> updateTeacher(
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
    public ResponseEntity<List<Object>> getUsersByRole(
            @PathVariable String role) {

        Role selectedRole;

        try {
            selectedRole = Role.valueOf(
                    role.trim().toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid role: " + role
            );
        }

        return ResponseEntity.ok(
                authService.getUsersByRole(selectedRole)
        );
    }


    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable String id) {

        return ResponseEntity.ok(
                authService.deleteUserById(id)
        );
    }
}
