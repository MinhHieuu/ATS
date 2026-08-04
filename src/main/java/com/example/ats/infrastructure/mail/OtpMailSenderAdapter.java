package com.example.ats.infrastructure.mail;

import com.example.ats.application.port.out.OtpMailSender;
import com.example.ats.infrastructure.config.OtpProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class OtpMailSenderAdapter implements OtpMailSender {
    private final JavaMailSender mailSender;
    private final OtpProperties otpProperties;

    // Co default rong: thieu application-local.yml thi app van khoi dong duoc,
    // chi khi gui mail moi bao loi (dung y do da ghi trong application.yml).
    @Value("${spring.mail.username:}")
    private String fromAddress;

    public OtpMailSenderAdapter(JavaMailSender mailSender, OtpProperties otpProperties) {
        this.mailSender = mailSender;
        this.otpProperties = otpProperties;
    }

    @Override
    public void sendOtp(String toEmail, String otp) {
        SimpleMailMessage message = new SimpleMailMessage();
        if (fromAddress != null && !fromAddress.isBlank()) {
            message.setFrom(fromAddress);
        }
        message.setTo(toEmail);
        message.setSubject("Mã xác thực tài khoản ATS");
        message.setText("Mã OTP xác thực tài khoản của bạn là: " + otp
                + ". Mã có hiệu lực trong " + otpProperties.expirationMinutes() + " phút.");
        mailSender.send(message);
    }
}
