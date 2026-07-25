package com.example.ats.application.service;

import com.example.ats.application.port.in.OtpUseCase;
import com.example.ats.application.port.out.OtpMailSender;
import com.example.ats.application.port.out.OtpRepository;
import com.example.ats.application.port.out.UserRepository;
import com.example.ats.domain.exception.BusinessRuleException;
import com.example.ats.domain.model.User;
import com.example.ats.infrastructure.config.OtpProperties;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
public class OtpService implements OtpUseCase {
    private final OtpRepository otpRepository;
    private final OtpMailSender otpMailSender;
    private final UserRepository userRepository;
    private final OtpProperties otpProperties;
    private static final SecureRandom RANDOM = new SecureRandom();

    public OtpService(OtpRepository otpRepository, OtpMailSender otpMailSender,
                      UserRepository userRepository, OtpProperties otpProperties) {
        this.otpRepository = otpRepository;
        this.otpMailSender = otpMailSender;
        this.userRepository = userRepository;
        this.otpProperties = otpProperties;
    }

    @Override
    public void generateAndSend(String email) {
        // Chi gui OTP cho tai khoan da ton tai va chua xac thuc.
        // findByEmail nem ResourceNotFoundException (404) neu email khong ton tai.
        User user = userRepository.findByEmail(email);
        if (Boolean.TRUE.equals(user.getEmailVerified())) {
            throw new BusinessRuleException("Email is already verified");
        }
        String otp = generateOtp(otpProperties.length());
        otpRepository.save(email, otp, Duration.ofMinutes(otpProperties.expirationMinutes()));
        otpMailSender.sendOtp(email, otp);
    }

    @Override
    public void verify(String email, String otp) {
        String stored = otpRepository.find(email)
                .orElseThrow(() -> new BusinessRuleException("OTP is invalid or expired"));
        if (!stored.equals(otp)) {
            throw new BusinessRuleException("OTP is invalid or expired");
        }
        User user = userRepository.findByEmail(email);
        user.setEmailVerified(true);
        userRepository.save(user);
        otpRepository.delete(email);
    }

    // Sinh ma OTP so ngau nhien, dem 0 ben trai cho du do dai cau hinh.
    private String generateOtp(int length) {
        int bound = (int) Math.pow(10, length);
        return String.format("%0" + length + "d", RANDOM.nextInt(bound));
    }
}
