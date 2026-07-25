package com.example.ats.application.port.out;

public interface OtpMailSender {
    void sendOtp(String toEmail, String otp);
}
