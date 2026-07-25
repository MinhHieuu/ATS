package com.example.ats.application.port.in;

public interface OtpUseCase {
    void generateAndSend(String email);
    void verify(String email, String otp);
}
