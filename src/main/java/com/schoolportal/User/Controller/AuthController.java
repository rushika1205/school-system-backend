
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

    // SEND REGISTRATION OTP
    @PostMapping("/send-otp")
    public ResponseEntity<Map<String, String>> sendOtp(
            @RequestParam String email) {

        return ResponseEntity.ok(
                authService.sendRegistrationOtp(email)
        );
    }

    // VERIFY REGISTRATION OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, String>> verifyOtp(
            @RequestBody OtpRequest request) {

        return ResponseEntity.ok(
                authService.verifyCommonOtp(request)
        );
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @RequestBody CommonRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.register(request)
        );
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }

    // APPROVE USER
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

    // FORGOT PASSWORD
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @RequestParam String email) {

        return ResponseEntity.ok(
                authService.forgotPassword(email)
        );
    }

    // VERIFY RESET OTP
    @PostMapping("/verify-reset-otp")
    public ResponseEntity<Map<String, String>> verifyResetOtp(
            @RequestBody OtpRequest request) {

        return ResponseEntity.ok(
                authService.verifyResetOtp(request)
        );
    }

    // RESET PASSWORD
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

    // UPDATE USER
    @PutMapping("/update-user/{id}")
    public ResponseEntity<Map<String, String>> updateUser(
            @PathVariable String id,
            @RequestBody RegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateUser(id, request)
        );
    }

    // PENDING USERS
    @GetMapping("/pending-users")
    public ResponseEntity<List<PendingUserResponse>> getPendingUsers() {

        return ResponseEntity.ok(
                authService.getPendingUsers()
        );
    }

    // APPROVED USERS
    @GetMapping("/approved-users")
    public ResponseEntity<List<PendingUserResponse>> getApprovedUsers() {

        return ResponseEntity.ok(
                authService.getApprovedUsers()
        );
    }

    // ADMIN LOGIN
    @PostMapping("/admin-login")
    public ResponseEntity<Map<String, String>> adminLogin(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.adminLogin(request)
        );
    }

    // UPDATE ADMIN
    @PutMapping("/update-admin/{id}")
    public ResponseEntity<Map<String, String>> updateAdmin(
            @PathVariable String id,
            @RequestBody AdminRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateAdmin(id, request)
        );
    }

    // UPDATE TEACHER
    @PutMapping("/update-teacher/{id}")
    public ResponseEntity<Map<String, String>> updateTeacher(
            @PathVariable String id,
            @RequestBody TeacherRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateTeacher(id, request)
        );
    }

    // GET ALL USERS - ADMIN ONLY
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<List<Object>> getAllUsers() {

        return ResponseEntity.ok(
                authService.getAllUsers()
        );
    }

    // GET USER BY MONGODB ID
    @GetMapping("/users/{id}")
    public ResponseEntity<UserResponseDto> getUserById(
            @PathVariable String id) {

        return ResponseEntity.ok(
                authService.getUserById(id)
        );
    }

    // GET USERS BY ROLE - ADMIN ONLY
    @GetMapping("/role/{role}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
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

    // DELETE USER - ADMIN ONLY
    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable String id) {

        return ResponseEntity.ok(
                authService.deleteUserById(id)
        );
    }
}
