package com.schoolportal.User.Service;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendOtp(String to, String otp, String purpose) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("School Portal - " + purpose + " OTP");
        message.setText("Your OTP is: " + otp
                + "\\nIt expires in 5 minutes. Do not share this code.");
        mailSender.send(message);
    }
}
