
package com.schoolportal.User.Controller;

import com.schoolportal.User.DTO.*;
import com.schoolportal.User.Password.PassWordReset;
import com.schoolportal.User.Service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
            @RequestParam String email,
            @RequestParam String role) {

        return ResponseEntity.ok(
                authService.sendCommonOtp(email, role)
        );
    }


    @PostMapping("/verify-otp")
    public ResponseEntity<String> verifyOtp(
            @RequestBody OtpRequest request,
            @RequestParam String role) {

        return ResponseEntity.ok(
                authService.verifyCommonOtp(request, role)
        );
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegistrationRequest request) {

        return ResponseEntity.ok(
                authService.register(request)
        );
    }



    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequest request) {

        return ResponseEntity.ok(
                authService.login(request)
        );
    }


    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @RequestParam String email) {

        authService.forgotPassword(email);

        return ResponseEntity.ok(
                "If the account exists, a reset link will be sent."
        );
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(
            @Valid @RequestBody PassWordReset request) {

        authService.resetPassword(
                request.getToken(),
                request.getNewPassword()
        );

        return ResponseEntity.ok(
                "Password reset successfully"
        );
    }




    @PostMapping("/register-admin")
    public ResponseEntity<String> registerAdmin(
            @RequestBody AdminRegistrationRequest request) {

        return ResponseEntity.ok(
                authService.registerAdmin(request)
        );
    }




    @PostMapping("/register-teacher")
    public String registerTeacher(
            @RequestBody TeacherRegistrationRequest request) {

        return authService.registerTeacher(request);
    }

    @PostMapping("/teacher-login")
    public String teacherLogin(
            @RequestBody LoginRequest request) {

        return authService.teacherLogin(request);
    }


    @PutMapping("/update-user/{id}")
    public ResponseEntity<String> updateUser(
            @PathVariable String id,
            @RequestBody RegistrationRequest request) {

        return ResponseEntity.ok(
                authService.updateUser(id, request)
        );
    }




    @DeleteMapping("/delete-user/{id}")
    public ResponseEntity<String> deleteUser(
            @PathVariable String id) {

        return ResponseEntity.ok(
                authService.deleteUser(id)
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


    @DeleteMapping("/delete-admin/{id}")
    public ResponseEntity<String> deleteAdmin(
            @PathVariable String id) {

        return ResponseEntity.ok(
                authService.deleteAdmin(id)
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




    @DeleteMapping("/delete-teacher/{id}")
    public ResponseEntity<String> deleteTeacher(
            @PathVariable String id) {

        return ResponseEntity.ok(
                authService.deleteTeacher(id)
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


    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<Object>> getUsersByRole(
            @PathVariable String role) {

        return ResponseEntity.ok(
                authService.getUsersByRole(role)
        );
    }
}