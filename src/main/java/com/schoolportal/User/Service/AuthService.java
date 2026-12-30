
package com.schoolportal.User.Service;

import com.schoolportal.User.AdminRegistraion.Admin;
import com.schoolportal.User.AdminRegistraion.AdminRepository;
import com.schoolportal.User.DTO.*;
import com.schoolportal.User.Exception.*;
import com.schoolportal.User.JwtService.JwtService;
import com.schoolportal.User.Login.EmailOTP;
import com.schoolportal.User.Login.EmailOtpRepository;
import com.schoolportal.User.Registration.EmployeeIdGenerator;
import com.schoolportal.User.Registration.RegisterRepository;
import com.schoolportal.User.Registration.Registration;
import com.schoolportal.User.StaffRegistraion.*;
import com.schoolportal.User.Enum.Role;
import com.schoolportal.User.Registration.EmployeeIdGenerator;



import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.schoolportal.User.Enum.Role.*;

@Service
public class AuthService {

    private final RegisterRepository registerRepository;
    private final TeacherRepository teacherRepository;
    private final AdminRepository adminRepository;
    private final EmailOtpRepository emailOtpRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final JwtService jwtService;
    private final NonTeachingRepository nonTeachingRepository;
    private final HodRepository hodRepository;
    private final EmployeeIdGenerator employeeIdGenerator;



    private static final String EMAIL_VERIFICATION =
            "EMAIL_VERIFICATION";

    private static final String FORGOT_PASSWORD =
            "FORGOT_PASSWORD";


    private final SecureRandom random = new SecureRandom();

    public AuthService(
            RegisterRepository registerRepository,
            TeacherRepository teacherRepository,
            AdminRepository adminRepository,
            EmailOtpRepository emailOtpRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            JwtService jwtService,NonTeachingRepository nonTeachingRepository,
            HodRepository hodRepository,EmployeeIdGenerator employeeIdGenerator) {

        this.registerRepository = registerRepository;
        this.teacherRepository = teacherRepository;
        this.adminRepository = adminRepository;
        this.emailOtpRepository = emailOtpRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.jwtService = jwtService;
        this.nonTeachingRepository = nonTeachingRepository;
        this.hodRepository = hodRepository;
        this.employeeIdGenerator = employeeIdGenerator;
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new InvalidEmailException("Email is required");
        }

        email = email.trim().toLowerCase();

        if (!email.matches(
                "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            throw new InvalidEmailException("Invalid email address");
        }

        return email;
    }

    private boolean emailAlreadyExists(String email) {

        return registerRepository.existsByEmail(email)
                || teacherRepository.existsByEmail(email)
                || adminRepository.existsByEmail(email)
                || nonTeachingRepository.existsByEmail(email)
                || hodRepository.existsByEmail(email);
    }

    private void validatePassword(
            String password,
            String confirmPassword) {

        if (password == null ||
                confirmPassword == null ||
                password.length() < 8 ||
                !password.equals(confirmPassword)) {

            throw new InvalidPasswordException(
                    "Passwords must match and contain at least 8 characters");
        }
    }

    public Map<String, String> register(CommonRegistrationRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration details are required");
        }

        if (request.getRole() == null) {
            throw new IllegalArgumentException(
                    "Role is required");
        }


        String email = normalizeEmail(request.getEmail());


        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        validatePassword(
                request.getPassword(),
                request.getConfirmPassword());


        EmailOTP otp = getVerifiedOtp(
                email,
                EMAIL_VERIFICATION);


        switch (request.getRole()) {

            case STUDENT: {

                requireText(request.getFullname(), "Fullname");
                requireText(request.getUsername(), "Username");

                Registration user = new Registration();

                user.setEmail(email);
                user.setFullname(request.getFullname().trim());
                user.setUsername(request.getUsername().trim());

                user.setPassword(
                        passwordEncoder.encode(request.getPassword()));

                user.setMobileNo(request.getMobileNo());
                user.setGender(request.getGender());
                user.setStd(request.getStd());


                user.setStd(request.getStd());

                if (request.getBirthDate() == null) {
                    throw new IllegalArgumentException("Birthdate is required");
                }

                user.setBirthDate(request.getBirthDate());

                user.setAddress(request.getAddress());
                user.setRole("STUDENT");
                user.setAddress(request.getAddress());

                user.setRole("STUDENT");
                user.setEmailVerified(true);

                Registration savedUser =
                        registerRepository.save(user);

                emailOtpRepository.delete(otp);

                return Map.of(
                        "message", "Registration completed successfully",
                        "role", request.getRole().name()
                );
            }

            case TEACHER: {

                requireText(request.getFullname(), "Fullname");
                requireText(request.getUsername(), "Username");

                Teacher teacher = new Teacher();

                long count = teacherRepository.count();
                teacher.setEmpId(employeeIdGenerator.generateTeacherId(count));
                teacher.setFullname(request.getFullname().trim());
                teacher.setUsername(request.getUsername());
                teacher.setEmail(email);

                teacher.setPassword(
                        passwordEncoder.encode(request.getPassword()));

                teacher.setDepartment(request.getDepartment());
                teacher.setJoiningDate(request.getJoiningDate());
                teacher.setMobileNo(request.getMobileNo());
                teacher.setGender(request.getGender());
                teacher.setSubject(request.getSubject());
                teacher.setQualification(request.getQualification());
                teacher.setExperience(request.getExperience());
                teacher.setJoiningDate(request.getJoiningDate());

                teacher.setEmailVerified(true);
                teacher.setAccountStatus("ACTIVE");

                Teacher savedTeacher =
                        teacherRepository.save(teacher);

                emailOtpRepository.delete(otp);

                return Map.of(
                        "message", "Registration completed successfully",
                        "role", request.getRole().name()
                );
            }

            case HOD: {


                requireText(request.getFullname(), "Fullname");
                requireText(request.getUsername(), "Username");

                Hod hod = new Hod();

                long count = hodRepository.count();

                hod.setEmpId(employeeIdGenerator.generateHodId(count));
                hod.setFullname(request.getFullname());
                hod.setUsername(request.getUsername());
                hod.setEmail(email);

                hod.setPassword(
                        passwordEncoder.encode(request.getPassword()));

                hod.setDepartment(request.getDepartment());
                hod.setJoiningDate(request.getJoiningDate());
                hod.setMobileNo(request.getMobileNo());
                hod.setGender(request.getGender());
                hod.setQualification(request.getQualification());
                hod.setExperience(request.getHodExperience());

                hod.setRole("HOD");
                hod.setEmailVerified(true);
                hod.setAccountStatus("ACTIVE");

                Hod savedHod = hodRepository.save(hod);

                emailOtpRepository.delete(otp);

                return Map.of(
                        "message", "Registration completed successfully",
                        "role", request.getRole().name()
                );
            }

            case NONTEACHING: {


                requireText(request.getFullname(), "Fullname");
                requireText(request.getUsername(), "Username");
                requireText(request.getPosition(), "Position");

                NonTeaching nonTeaching = new NonTeaching();

                nonTeaching.setEmpId(request.getEmpId());
                nonTeaching.setFullname(request.getFullname());
                nonTeaching.setUsername(request.getUsername());
                nonTeaching.setEmail(email);

                nonTeaching.setPassword(
                        passwordEncoder.encode(request.getPassword()));

                nonTeaching.setDepartment(request.getDepartment());
                nonTeaching.setJoiningDate(request.getJoiningDate());
                nonTeaching.setPosition(request.getPosition());
                nonTeaching.setMobileNo(request.getMobileNo());
                nonTeaching.setGender(request.getGender());
                nonTeaching.setQualification(request.getQualification());

                nonTeaching.setRole("NONTEACHING");
                nonTeaching.setEmailVerified(true);
                nonTeaching.setAccountStatus("ACTIVE");

                NonTeaching savedUser =
                        nonTeachingRepository.save(nonTeaching);

                emailOtpRepository.delete(otp);
                return Map.of(
                        "message", "Registration completed successfully",
                        "role", request.getRole().name()
                );
            }

            case ADMIN: {

                requireText(request.getAdminName(), "Admin name");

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

                emailOtpRepository.delete(otp);

                return Map.of(
                        "message", "Registration completed successfully",
                        "role", request.getRole().name()
                );
            }

            default:
                throw new IllegalArgumentException(
                        "Invalid registration role");
        }
    }
    private EmailOTP getVerifiedOtp(
            String email,
            String purpose) {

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
    private void requireText(String value, String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required");
        }
    }


    public String sendCommonOtp(
            String inputEmail,
            String requestedPurpose) {

        String email = normalizeEmail(inputEmail);

        if (requestedPurpose == null ||
                requestedPurpose.isBlank()) {

            throw new IllegalArgumentException(
                    "OTP purpose is required");
        }

        String purpose = requestedPurpose.trim().toUpperCase();

        switch (purpose) {

            case "REGISTRATION":
            case "EMAIL_VERIFICATION":

                if (emailAlreadyExists(email)) {

                    throw new EmailAlreadyExistsException(
                            "Email already registered");
                }

                return sendOtp(email, EMAIL_VERIFICATION);

            case "RESET_PASSWORD":
            case "FORGOT_PASSWORD":

                if (emailAlreadyExists(email)) {

                    sendOtp(email, FORGOT_PASSWORD);
                }
                return "If the account exists, a password reset OTP has been sent.";

            default:

                throw new IllegalArgumentException(
                        "Invalid OTP purpose");
        }
    }
    public String sendRegistrationOtp(String inputEmail) {

        String email = normalizeEmail(inputEmail);

        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        return sendOtp(email, EMAIL_VERIFICATION);
    }


    public String verifyCommonOtp(OtpRequest request) {

        verifyOtp(request, EMAIL_VERIFICATION);

        return "Email verified successfully";
    }

    private String sendOtp(
            String inputEmail,
            String purpose) {

        String email = normalizeEmail(inputEmail);

        String otp = String.format(
                "%06d",
                random.nextInt(1_000_000));

        EmailOTP emailOTP = new EmailOTP();

        emailOTP.setEmail(email);
        emailOTP.setOtpHash(passwordEncoder.encode(otp));
        emailOTP.setPurpose(purpose);

        emailOTP.setExpiryTime(
                LocalDateTime.now().plusMinutes(10));

        emailOTP.setAttempts(0);
        emailOTP.setVerified(false);

        emailOtpRepository.deleteByEmailAndPurpose(
                email, purpose);

        emailOtpRepository.save(emailOTP);


        emailService.sendOtp(email, otp, purpose);

        return purpose + " OTP sent successfully";
    }


    private void verifyOtp(
            OtpRequest request,
            String purpose) {

        if (request == null) {
            throw new InvalidOtpException(
                    "OTP request is required");
        }

        String email = normalizeEmail(request.getEmail());

        EmailOTP otp = emailOtpRepository
                .findFirstByEmailAndPurposeOrderByExpiryTimeDesc(
                        email, purpose)
                .orElseThrow(() ->
                        new InvalidOtpException(
                                "OTP not found"));

        if (otp.isVerified()) {

            throw new InvalidOtpException(
                    "OTP already used");
        }

        if (otp.getExpiryTime() == null ||
                otp.getExpiryTime().isBefore(LocalDateTime.now())) {

            emailOtpRepository.delete(otp);

            throw new InvalidOtpException(
                    "OTP expired");
        }

        if (otp.getAttempts() >= 5) {

            emailOtpRepository.delete(otp);

            throw new InvalidOtpException(
                    "Maximum OTP attempts exceeded");
        }

        if (request.getOtp() == null ||
                !request.getOtp().matches("\\d{6}")) {

            throw new InvalidOtpException(
                    "Enter a valid 6-digit OTP");
        }

        if (!passwordEncoder.matches(
                request.getOtp(),
                otp.getOtpHash())) {

            otp.setAttempts(otp.getAttempts() + 1);

            emailOtpRepository.save(otp);

            throw new InvalidOtpException(
                    "Invalid OTP");
        }

        otp.setVerified(true);

        emailOtpRepository.save(otp);
    }

    public  Map<String, String> register(RegistrationRequest request) {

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

        EmailOTP otp = getVerifiedOtp(
                email, EMAIL_VERIFICATION);

        Registration user = new Registration();

        user.setEmail(email);
        user.setFullname(request.getFullname().trim());
        user.setUsername(request.getUsername().trim());

        user.setPassword(
                passwordEncoder.encode(request.getPassword()));

        user.setMobileNo(request.getMobileNo());
        user.setGender(request.getGender());
        user.setRole("STUDENT");
        user.setStd(request.getStd());
        user.setEmailVerified(true);

        registerRepository.save(user);

        emailOtpRepository.delete(otp);

        return Map.of("message", "Student registration completed successfully");
    }



    public  Map<String, String> registerHod(HodRegistrationRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        validatePassword(
                request.getPassword(),
                request.getConfirmPassword());

        EmailOTP otp = getVerifiedOtp(
                email, EMAIL_VERIFICATION);

        Hod hod = new Hod();


        hod.setFullname(request.getFullname());
        hod.setUsername(request.getUsername());
        hod.setEmail(email);

        hod.setPassword(
                passwordEncoder.encode(request.getPassword()));

        hod.setDepartment(request.getDepartment());
        hod.setMobileNo(request.getMobileNo());
        hod.setGender(request.getGender());
        hod.setQualification(request.getQualification());
        hod.setExperience(request.getExperience());

        hod.setRole("HOD");
        hod.setEmailVerified(true);
        hod.setAccountStatus("ACTIVE");

        Hod savedHod = hodRepository.save(hod);

        emailOtpRepository.delete(otp);

        return Map.of("message", "HOD registration completed successfully");
    }

    public   Map<String, String> registerTeacher(
            TeacherRegistrationRequest request) {


        String email = normalizeEmail(request.getEmail());

        if (emailAlreadyExists(email)) {

            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        validatePassword(
                request.getPassword(),
                request.getConfirmPassword());

        EmailOTP otp = getVerifiedOtp(
                email, EMAIL_VERIFICATION);

        Teacher teacher = new Teacher();

        long count = teacherRepository.count();
        teacher.setEmpId(
                employeeIdGenerator.generateTeacherId(count));
        teacher.setFullname(request.getFullname().trim());
        teacher.setUsername(request.getUsername());
        teacher.setEmail(email);

        teacher.setPassword(
                passwordEncoder.encode(request.getPassword()));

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

        return Map.of("message", "Teacher registration completed successfully");
    }

    public Map<String, String> registerNonTeaching(
            NonTeachingRegistrationRequest request) {

        String email = normalizeEmail(request.getEmail());

        if (emailAlreadyExists(email)) {
            throw new EmailAlreadyExistsException(
                    "Email already registered");
        }

        validatePassword(
                request.getPassword(),
                request.getConfirmpassword());

        EmailOTP otp = getVerifiedOtp(
                email, EMAIL_VERIFICATION);

        NonTeaching nonTeaching = new NonTeaching();


        nonTeaching.setFullname(request.getFullname());
        nonTeaching.setUsername(request.getUsername());
        nonTeaching.setEmail(email);

        nonTeaching.setPassword(
                passwordEncoder.encode(request.getPassword()));

        nonTeaching.setDepartment(request.getDepartment());

        nonTeaching.setPosition(request.getPosition());

        nonTeaching.setMobileNo(request.getMobileNo());
        nonTeaching.setGender(request.getGender());
        nonTeaching.setQualification(request.getQualification());

        nonTeaching.setRole("NONTEACHING");
        nonTeaching.setEmailVerified(true);
        nonTeaching.setAccountStatus("ACTIVE");

        NonTeaching savedUser =
                nonTeachingRepository.save(nonTeaching);

        emailOtpRepository.delete(otp);

        return Map.of("message", "Teacher registration completed successfully");
    }

    public String registerAdmin(
            AdminRegistrationRequest request) {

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

        EmailOTP otp = getVerifiedOtp(
                email, EMAIL_VERIFICATION);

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



    public Map<String, String> login(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        Optional<Registration> userOptional =
                registerRepository.findByEmail(email);

        if (userOptional.isPresent()) {

            Registration user = userOptional.get();

            if (!passwordEncoder.matches(
                    request.getPassword(), user.getPassword())) {
                throw new InvalidPasswordException(
                        "Invalid email or password");
            }

            if (!user.isEmailVerified()) {
                throw new EmailNotVerifiedException(
                        "Please verify your email");
            }

            return loginResponse(user.getEmail(), user.getRole());
        }

        Optional<Teacher> teacherOptional =
                teacherRepository.findByEmail(email);

        if (teacherOptional.isPresent()) {

            Teacher teacher = teacherOptional.get();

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

            return loginResponse(teacher.getEmail(), "TEACHER");
        }

        Optional<NonTeaching> nonTeachingOptional =
                nonTeachingRepository.findByEmail(email);

        if (nonTeachingOptional.isPresent()) {

            NonTeaching nonTeaching = nonTeachingOptional.get();

            if (!passwordEncoder.matches(
                    request.getPassword(), nonTeaching.getPassword())) {
                throw new InvalidPasswordException(
                        "Invalid email or password");
            }

            if (!nonTeaching.isEmailVerified() ||
                    !"ACTIVE".equals(nonTeaching.getAccountStatus())) {
                throw new EmailNotVerifiedException(
                        "Non-Teaching account is not active");
            }

            return loginResponse(nonTeaching.getEmail(), "NONTEACHING");
        }

        Optional<Hod> hodOptional =
                hodRepository.findByEmail(email);

        if (hodOptional.isPresent()) {

            Hod hod = hodOptional.get();

            if (!passwordEncoder.matches(
                    request.getPassword(), hod.getPassword())) {
                throw new InvalidPasswordException(
                        "Invalid email or password");
            }

            if (!hod.isEmailVerified() ||
                    !"ACTIVE".equals(hod.getAccountStatus())) {
                throw new EmailNotVerifiedException(
                        "HOD account is not active");
            }

            return loginResponse(hod.getEmail(), "HOD");
        }

        throw new InvalidPasswordException(
                "Invalid email or password");
    }

    private Map<String, String> loginResponse(
            String email, String role) {

        String token = jwtService.generateToken(email, role);

        return Map.of(
                "token", token,
                "email", email,
                "role", role
        );
    }



    public String adminLogin(LoginRequest request) {

        String email = normalizeEmail(request.getEmail());

        Admin admin = adminRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new InvalidPasswordException(
                                "Invalid email or password"));

        if (!passwordEncoder.matches(
                request.getPassword(),
                admin.getPassword())) {

            throw new InvalidPasswordException(
                    "Invalid email or password");
        }

        if (!admin.isEmailVerified() ||
                !"ACTIVE".equals(admin.getAccountStatus())) {

            throw new EmailNotVerifiedException(
                    "Admin account is not active");
        }

        return jwtService.generateToken(
                admin.getEmail(),
                "ADMIN");
    }


    public String forgotPassword(String inputEmail) {

        String email = normalizeEmail(inputEmail);

        if (emailAlreadyExists(email)) {

            sendOtp(email, FORGOT_PASSWORD);
        }

        return "If the account exists, a password reset OTP has been sent.";
    }



    public String verifyResetOtp(OtpRequest request) {

        verifyOtp(request, FORGOT_PASSWORD);

        return "Password reset OTP verified successfully";
    }



    public String resetPassword(
            String inputEmail,
            String newPassword) {

        String email = normalizeEmail(inputEmail);

        EmailOTP otp = getVerifiedOtp(email, FORGOT_PASSWORD);

        if (newPassword == null ||
                newPassword.isBlank() ||
                newPassword.length() < 8) {

            throw new InvalidPasswordException(
                    "Password must contain at least 8 characters");
        }

        String encodedPassword =
                passwordEncoder.encode(newPassword);

        if (registerRepository.existsByEmail(email)) {

            Registration user = registerRepository
                    .findByEmail(email)
                    .orElseThrow();

            user.setPassword(encodedPassword);
            registerRepository.save(user);
        }

        else if (teacherRepository.existsByEmail(email)) {

            Teacher teacher = teacherRepository
                    .findByEmail(email)
                    .orElseThrow();

            teacher.setPassword(encodedPassword);
            teacherRepository.save(teacher);
        }

        else if (nonTeachingRepository.existsByEmail(email)) {

            NonTeaching nonTeaching = nonTeachingRepository
                    .findByEmail(email)
                    .orElseThrow();

            nonTeaching.setPassword(encodedPassword);
            nonTeachingRepository.save(nonTeaching);
        }

        else if (hodRepository.existsByEmail(email)) {

            Hod hod = hodRepository
                    .findByEmail(email)
                    .orElseThrow();

            hod.setPassword(encodedPassword);
            hodRepository.save(hod);
        }

        else if (adminRepository.existsByEmail(email)) {

            Admin admin = adminRepository
                    .findByEmail(email)
                    .orElseThrow();

            admin.setPassword(encodedPassword);
            adminRepository.save(admin);
        }

        else {
            throw new IllegalArgumentException("User not found");
        }

        emailOtpRepository.delete(otp);

        return "Password reset successfully";
    }



    public String updateUser(
            String id,
            RegistrationRequest request) {

        Registration user = registerRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found"));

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

    public String updateTeacher(
            String id,
            TeacherRegistrationRequest request) {

        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Teacher not found"));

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


    public String updateAdmin(
            String id,
            AdminRegistrationRequest request) {

        Admin admin = adminRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Admin not found"));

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

    public List<Object> getAllUsers() {

        List<Object> users = new ArrayList<>();

        registerRepository.findAll()
                .stream()
                .filter(user -> !user.isDeleted())
                .forEach(users::add);

        teacherRepository.findAll()
                .stream()
                .filter(user -> !user.isDeleted())
                .forEach(users::add);

        nonTeachingRepository.findAll()
                .stream()
                .filter(user -> !user.isDeleted())
                .forEach(users::add);

        hodRepository.findAll()
                .stream()
                .filter(user -> !user.isDeleted())
                .forEach(users::add);

        adminRepository.findAll()
                .stream()
                .filter(user -> !user.isDeleted())
                .forEach(users::add);

        return users;
    }



    public Object getUserById(String id) {

        Optional<Registration> student =
                registerRepository.findById(id);

        if (student.isPresent()) {
            return student.get();
        }

        Optional<Teacher> teacher =
                teacherRepository.findById(id);

        if (teacher.isPresent()) {
            return teacher.get();
        }

        Optional<NonTeaching> nonTeaching =
                nonTeachingRepository.findById(id);

        if (nonTeaching.isPresent()) {
            return nonTeaching.get();
        }

        Optional<Hod> hod =
                hodRepository.findById(id);

        if (hod.isPresent()) {
            return hod.get();
        }

        Optional<Admin> admin =
                adminRepository.findById(id);

        if (admin.isPresent()) {
            return admin.get();
        }

        throw new IllegalArgumentException("User not found");
    }


    public List<Object> getUsersByRole(Role role) {

        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }

        List<Object> users = new ArrayList<>();

        switch (role) {

            case STUDENT:
                users.addAll(registerRepository.findAll());
                break;

            case TEACHER:
                users.addAll(teacherRepository.findAll());
                break;

            case NONTEACHING:
                users.addAll(nonTeachingRepository.findAll());
                break;

            case HOD:
                users.addAll(hodRepository.findAll());
                break;

            case ADMIN:
                users.addAll(adminRepository.findAll());
                break;

            default:
                throw new IllegalArgumentException("Invalid role");
        }

        return users;
    }


    public String deleteUserById(String id) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("User ID is required");
        }

        Optional<Registration> student =
                registerRepository.findById(id);

        if (student.isPresent()) {

            Registration user = student.get();

            if (user.isDeleted()) {
                return "Student is already deleted";
            }

            user.setDeleted(true);
            registerRepository.save(user);

            return "Student soft deleted successfully";
        }

        Optional<Teacher> teacher =
                teacherRepository.findById(id);

        if (teacher.isPresent()) {

            Teacher user = teacher.get();

            if (user.isDeleted()) {
                return "Teacher is already deleted";
            }

            user.setDeleted(true);
            teacherRepository.save(user);

            return "Teacher soft deleted successfully";
        }

        Optional<NonTeaching> nonTeaching =
                nonTeachingRepository.findById(id);

        if (nonTeaching.isPresent()) {

            NonTeaching user = nonTeaching.get();

            if (user.isDeleted()) {
                return "Non-teaching staff is already deleted";
            }

            user.setDeleted(true);
            nonTeachingRepository.save(user);

            return "Non-teaching staff soft deleted successfully";
        }

        Optional<Hod> hod =
                hodRepository.findById(id);

        if (hod.isPresent()) {

            Hod user = hod.get();

            if (user.isDeleted()) {
                return "HOD is already deleted";
            }

            user.setDeleted(true);
            hodRepository.save(user);

            return "HOD soft deleted successfully";
        }

        Optional<Admin> admin =
                adminRepository.findById(id);

        if (admin.isPresent()) {

            Admin user = admin.get();

            if (user.isDeleted()) {
                return "Admin is already deleted";
            }

            user.setDeleted(true);
            adminRepository.save(user);

            return "Admin soft deleted successfully";
        }

        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "User not found with ID: " + id
        );
    }

}

