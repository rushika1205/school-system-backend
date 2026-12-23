
package com.schoolportal.User.Service;

import com.schoolportal.User.AdminRegistraion.Admin;
import com.schoolportal.User.AdminRegistraion.AdminRepository;
import com.schoolportal.User.DTO.*;
import com.schoolportal.User.Exception.*;
import com.schoolportal.User.JwtService.JwtService;
import com.schoolportal.User.Login.EmailOTP;
import com.schoolportal.User.Login.EmailOtpRepository;
import com.schoolportal.User.Password.PassWordResetToken;
import com.schoolportal.User.Password.passWordResetRepository;
import com.schoolportal.User.Registration.RegisterRepository;
import com.schoolportal.User.Registration.Registration;
import com.schoolportal.User.StaffRegistraion.Teacher;
import com.schoolportal.User.StaffRegistraion.TeacherRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class AuthService {

    private final RegisterRepository registerRepository;
    private final TeacherRepository teacherRepository;
    private final AdminRepository adminRepository;
    private final EmailOtpRepository emailOtpRepository;
    private final passWordResetRepository passWordResetRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;

    private final SecureRandom random = new SecureRandom();


    public AuthService(
            RegisterRepository registerRepository,
            TeacherRepository teacherRepository,
            AdminRepository adminRepository,
            EmailOtpRepository emailOtpRepository,
            passWordResetRepository passWordResetRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            JwtService jwtService,
            JavaMailSender mailSender) {

        this.registerRepository = registerRepository;
        this.teacherRepository = teacherRepository;
        this.adminRepository = adminRepository;
        this.emailOtpRepository = emailOtpRepository;
        this.passWordResetRepository = passWordResetRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new InvalidEmailException("Email is required");
        }

        email = email.trim().toLowerCase();

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new InvalidEmailException("Invalid email address");
        }

        return email;
    }

    private boolean emailAlreadyExists(String email) {

        return registerRepository.existsByEmail(email)
                || teacherRepository.existsByEmail(email)
                || adminRepository.existsByEmail(email);
    }

    private void validatePassword(String password, String confirmPassword) {

        if (password == null ||
                confirmPassword == null ||
                password.length() < 8 ||
                !password.equals(confirmPassword)) {

            throw new InvalidPasswordException(
                    "Passwords must match and contain at least 8 characters");
        }
    }

    private EmailOTP getVerifiedOtp(String email, String purpose) {

        EmailOTP otp = emailOtpRepository
                .findFirstByEmailAndPurposeOrderByExpiryTimeDesc(
                        email, purpose)
                .orElseThrow(() ->
                        new EmailNotVerifiedException(
                                "Please verify your email first"));

        if (!otp.isVerified() ||
                otp.getExpiryTime() == null ||
                otp.getExpiryTime().isBefore(LocalDateTime.now())) {

            throw new EmailNotVerifiedException(
                    "Email verification required or OTP expired");
        }

        return otp;
    }

    private String getOtpPurpose(String role) {

        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Role is required");
        }

        switch (role.trim().toUpperCase()) {

            case "ROLE_USER":
            case "USER":
                return "REGISTRATION";

            case "ROLE_TEACHER":
            case "TEACHER":
                return "TEACHER";

            case "ROLE_ADMIN":
            case "ADMIN":
                return "ADMIN";

            default:
                throw new IllegalArgumentException("Invalid role");
        }
    }



    public String sendCommonOtp(String email, String role) {

        String purpose = getOtpPurpose(role);

        return sendOtp(email, purpose);
    }



    public String verifyCommonOtp(OtpRequest request, String role) {

        String purpose = getOtpPurpose(role);

        verifyOtp(request, purpose);

        return "Email verified successfully for " + role;
    }

    private String sendOtp(String email, String purpose) {

        email = normalizeEmail(email);

        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        String otp = String.format(
                "%04d", random.nextInt(10000));

        EmailOTP emailOTP = new EmailOTP();

        emailOTP.setEmail(email);
        emailOTP.setOtpHash(passwordEncoder.encode(otp));
        emailOTP.setPurpose(purpose);
        emailOTP.setExpiryTime(
                LocalDateTime.now().plusMinutes(5));
        emailOTP.setAttempts(0);
        emailOTP.setVerified(false);


        emailService.sendOtp(email, otp, purpose);

        emailOtpRepository.deleteByEmailAndPurpose(
                email, purpose);

        emailOtpRepository.save(emailOTP);

        return purpose + " OTP sent successfully";
    }




    private void verifyOtp(OtpRequest request, String purpose) {

        String email = normalizeEmail(request.getEmail());

        EmailOTP otp = emailOtpRepository
                .findFirstByEmailAndPurposeOrderByExpiryTimeDesc(
                        email, purpose)
                .orElseThrow(() ->
                        new InvalidOtpException("OTP not found"));

        if (otp.isVerified()) {
            throw new InvalidOtpException("OTP already used");
        }

        if (otp.getExpiryTime() == null ||
                otp.getExpiryTime().isBefore(LocalDateTime.now())) {

            emailOtpRepository.delete(otp);
            throw new InvalidOtpException("OTP expired");
        }

        if (otp.getAttempts() >= 5) {
            emailOtpRepository.delete(otp);
            throw new InvalidOtpException(
                    "Maximum OTP attempts exceeded");
        }

        if (request.getOtp() == null ||
                !request.getOtp().matches("\\d{4}")) {

            throw new InvalidOtpException(
                    "Enter a valid 4-digit OTP");
        }

        if (!passwordEncoder.matches(
                request.getOtp(), otp.getOtpHash())) {

            otp.setAttempts(otp.getAttempts() + 1);
            emailOtpRepository.save(otp);

            throw new InvalidOtpException("Invalid OTP");
        }

        otp.setVerified(true);
        emailOtpRepository.save(otp);
    }



    public String register(RegistrationRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        validatePassword(
                request.getPassword(),
                request.getConfirmPassword());

        if (request.getUsername() == null ||
                request.getUsername().isBlank()) {

            throw new IllegalArgumentException(
                    "Username is required");
        }

        EmailOTP otp = getVerifiedOtp(email, "REGISTRATION");

        Registration user = new Registration();

        user.setEmail(email);
        user.setUsername(request.getUsername().trim());
        user.setPassword(
                passwordEncoder.encode(request.getPassword()));
        user.setMobileNo(request.getMobileNo());
        user.setGender(request.getGender());
        user.setRole("ROLE_USER");
        user.setEmailVerified(true);

        registerRepository.save(user);
        emailOtpRepository.delete(otp);

        return "Student registration completed successfully";
    }



    public String registerTeacher(TeacherRegistrationRequest request) {


        String email = normalizeEmail(request.getEmail());


        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }


        validatePassword(
                request.getPassword(),
                request.getConfirmPassword()
        );


        if (request.getEmpId() == null ||
                request.getEmpId().isBlank()) {
            throw new IllegalArgumentException(
                    "Employee ID is required");
        }


        EmailOTP otp = getVerifiedOtp(email, "TEACHER");


        Teacher teacher = new Teacher();

        teacher.setEmpId(request.getEmpId().trim());
        teacher.setEmail(email);
        teacher.setPassword(
                passwordEncoder.encode(request.getPassword())
        );

        teacher.setDepartment(request.getDepartment());
        teacher.setMobileNo(request.getMobileNo());
        teacher.setGender(request.getGender());
        teacher.setSubject(request.getSubject());
        teacher.setQualification(request.getQualification());
        teacher.setExperience(request.getExperience());
        teacher.setJoiningDate(request.getJoiningDate());

        teacher.setEmailVerified(true);
        teacher.setAccountStatus("ACTIVE");


        Teacher savedTeacher = teacherRepository.save(teacher);

        emailOtpRepository.delete(otp);

        return "Teacher registered successfully. ID: "
                + savedTeacher.getId();
    }


    public String registerAdmin(AdminRegistrationRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        validatePassword(
                request.getPassword(),
                request.getConfirmPassword());

        if (request.getAdminName() == null ||
                request.getAdminName().isBlank()) {
            throw new IllegalArgumentException(
                    "Admin name is required");
        }

        EmailOTP otp = getVerifiedOtp(email, "ADMIN");

        Admin admin = new Admin();

        admin.setAdminName(request.getAdminName().trim());
        admin.setEmail(email);
        admin.setPassword(
                passwordEncoder.encode(request.getPassword()));
        admin.setDepartment(request.getDepartment());
        admin.setMobileNumber(request.getMobileNumber());
        admin.setEmailVerified(true);
        admin.setAccountStatus("ACTIVE");

        Admin savedAdmin = adminRepository.save(admin);

        if (savedAdmin.getAdminId() == null) {
            throw new RuntimeException(
                    "Admin was not saved with a MongoDB ID");
        }

        emailOtpRepository.delete(otp);

        return "Admin registered successfully. ID: "
                + savedAdmin.getAdminId();
    }

    public String login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        Registration user = registerRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new InvalidPasswordException(
                                "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            throw new InvalidPasswordException(
                    "Invalid email or password");
        }

        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException(
                    "Please verify your email");
        }

        return jwtService.generateToken(
                user.getEmail(), user.getRole());
    }

    public String teacherLogin(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        Teacher teacher = teacherRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new InvalidPasswordException(
                                "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), teacher.getPassword())) {

            throw new InvalidPasswordException(
                    "Invalid email or password");
        }

        if (!teacher.isEmailVerified() ||
                !"ACTIVE".equals(teacher.getAccountStatus())) {

            throw new EmailNotVerifiedException(
                    "Teacher account is not active");
        }

        return jwtService.generateToken(
                teacher.getEmail(), "ROLE_TEACHER");
    }


    public String adminLogin(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        Admin admin = adminRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new InvalidPasswordException(
                                "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(), admin.getPassword())) {

            throw new InvalidPasswordException(
                    "Invalid email or password");
        }

        if (!admin.isEmailVerified() ||
                !"ACTIVE".equals(admin.getAccountStatus())) {

            throw new EmailNotVerifiedException(
                    "Admin account is not active");
        }

        return jwtService.generateToken(
                admin.getEmail(), "ROLE_ADMIN");
    }


    public void forgotPassword(String inputEmail) {

        String email = normalizeEmail(inputEmail);

        String username;

        if (registerRepository.existsByEmail(email)) {

            username = registerRepository.findByEmail(email)
                    .orElseThrow().getUsername();

        } else if (teacherRepository.existsByEmail(email)) {

            username = teacherRepository.findByEmail(email)
                    .orElseThrow().getEmpId();

        } else if (adminRepository.existsByEmail(email)) {

            username = adminRepository.findByEmail(email)
                    .orElseThrow().getAdminName();

        } else {
            return;
        }


        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        String hashedToken = passwordEncoder.encode(token);


        passWordResetRepository.deleteByEmail(email);


        PassWordResetToken resetToken = new PassWordResetToken();

        resetToken.setEmail(email);
        resetToken.setHashToken(hashedToken);
        resetToken.setExpDate(
                LocalDateTime.now().plusMinutes(15));
        resetToken.setUsed(false);

        passWordResetRepository.save(resetToken);


        String resetLink =
                "http://localhost:3000/reset-password?token=" + token;


        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("School Portal - Password Reset");

        message.setText(
                "Hello " + username + ",\n\n" +
                        "You requested a password reset.\n\n" +
                        "Click the following link:\n" +
                        resetLink +
                        "\n\nThis link expires in 15 minutes."
        );

        mailSender.send(message);
    }

    public void resetPassword(String token, String newPassword) {

        if (token == null || token.isBlank()) {
            throw new InvalidResetTokenException(
                    "Reset token is required");
        }

        if (newPassword == null || newPassword.length() < 8) {
            throw new InvalidPasswordException(
                    "Password must contain at least 8 characters");
        }

        PassWordResetToken resetToken =
                passWordResetRepository.findAll()
                        .stream()
                        .filter(t -> !t.isUsed())
                        .filter(t -> t.getExpDate() != null &&
                                t.getExpDate().isAfter(LocalDateTime.now()))
                        .filter(t -> t.getHashToken() != null &&
                                passwordEncoder.matches(
                                        token,
                                        t.getHashToken()))
                        .findFirst()
                        .orElseThrow(() ->
                                new InvalidResetTokenException(
                                        "Invalid or expired reset token"));

        String email = resetToken.getEmail();

        String encodedPassword =
                passwordEncoder.encode(newPassword);

        if (registerRepository.existsByEmail(email)) {

            Registration user =
                    registerRepository.findByEmail(email).orElseThrow();

            user.setPassword(encodedPassword);
            registerRepository.save(user);

        } else if (teacherRepository.existsByEmail(email)) {

            Teacher teacher =
                    teacherRepository.findByEmail(email).orElseThrow();

            teacher.setPassword(encodedPassword);
            teacherRepository.save(teacher);

        } else if (adminRepository.existsByEmail(email)) {

            Admin admin =
                    adminRepository.findByEmail(email).orElseThrow();

            admin.setPassword(encodedPassword);
            adminRepository.save(admin);

        } else {
            throw new InvalidResetTokenException("Account not found");
        }

        resetToken.setUsed(true);
        passWordResetRepository.save(resetToken);
    }

    public String updateUser(String id, RegistrationRequest request) {

        Registration user = registerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        if (request.getUsername() != null &&
                !request.getUsername().isBlank()) {
            user.setUsername(request.getUsername().trim());
        }

        if (request.getMobileNo() != null) {
            user.setMobileNo(request.getMobileNo());
        }

        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }

        registerRepository.save(user);

        return "User updated successfully";
    }


    public String deleteUser(String id) {

        Registration user = registerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found"));

        registerRepository.delete(user);

        return "User deleted successfully";
    }


    public String updateTeacher(
            String id,
            TeacherRegistrationRequest request) {

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found"));

        if (request.getDepartment() != null) {
            teacher.setDepartment(request.getDepartment());
        }

        if (request.getMobileNo() != null) {
            teacher.setMobileNo(request.getMobileNo());
        }

        if (request.getGender() != null) {
            teacher.setGender(request.getGender());
        }

        if (request.getSubject() != null) {
            teacher.setSubject(request.getSubject());
        }

        if (request.getQualification() != null) {
            teacher.setQualification(request.getQualification());
        }

        if (request.getExperience() >= 0) {
            teacher.setExperience(request.getExperience());
        }

        if (request.getJoiningDate() != null) {
            teacher.setJoiningDate(request.getJoiningDate());
        }

        teacherRepository.save(teacher);

        return "Teacher updated successfully";
    }


    public String deleteTeacher(String id) {

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Teacher not found"));

        teacherRepository.delete(teacher);

        return "Teacher deleted successfully";
    }


    public String updateAdmin(
            String id,
            AdminRegistrationRequest request) {

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin not found"));

        if (request.getAdminName() != null &&
                !request.getAdminName().isBlank()) {
            admin.setAdminName(request.getAdminName());
        }

        if (request.getDepartment() != null) {
            admin.setDepartment(request.getDepartment());
        }

        if (request.getMobileNumber() != null) {
            admin.setMobileNumber(request.getMobileNumber());
        }

        adminRepository.save(admin);

        return "Admin updated successfully";
    }


    public String deleteAdmin(String id) {

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Admin not found"));

        adminRepository.delete(admin);

        return "Admin deleted successfully";
    }
    public List<Object> getAllUsers() {

        List<Object> users = new ArrayList<>();

        users.addAll(registerRepository.findAll());
        users.addAll(teacherRepository.findAll());
        users.addAll(adminRepository.findAll());

        return users;
    }

    public Object getUserById(String id) {

        if (registerRepository.existsById(id)) {
            return registerRepository.findById(id).get();
        }

        if (teacherRepository.existsById(id)) {
            return teacherRepository.findById(id).get();
        }

        if (adminRepository.existsById(id)) {
            return adminRepository.findById(id).get();
        }

        throw new IllegalArgumentException("User not found");
    }
    public List<Object> getUsersByRole(String role) {

        List<Object> users = new ArrayList<>();

        switch (role.toUpperCase()) {

            case "ROLE_USER":
                users.addAll(registerRepository.findAll());
                break;

            case "ROLE_TEACHER":
                users.addAll(teacherRepository.findAll());
                break;

            case "ROLE_ADMIN":
                users.addAll(adminRepository.findAll());
                break;

            default:
                throw new IllegalArgumentException("Invalid role");
        }

        return users;
    }

}
