package com.example.ats.application.service;

import com.example.ats.application.port.in.OtpUseCase;
import com.example.ats.application.port.out.OtpMailSender;
import com.example.ats.application.port.out.OtpRepository;
import com.example.ats.application.port.out.UserRepository;
import com.example.ats.domain.exception.BusinessRuleException;
import com.example.ats.domain.model.User;
import com.example.ats.infrastructure.config.OtpProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;

@Service
@Transactional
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
        // Chan spam gui mail: moi email chi duoc xin OTP moi sau mot khoang cho.
        Duration cooldown = Duration.ofSeconds(otpProperties.resendCooldownSeconds());
        if (!otpRepository.tryStartResendCooldown(email, cooldown)) {
            throw new BusinessRuleException("Please wait "
                    + otpProperties.resendCooldownSeconds() + " seconds before requesting another OTP");
        }
        String otp = generateOtp(otpProperties.length());
        otpRepository.save(email, otp, Duration.ofMinutes(otpProperties.expirationMinutes()));
        // Ma moi thi bo dem nhap sai cua ma cu cung phai reset.
        otpRepository.clearAttempts(email);
        otpMailSender.sendOtp(email, otp);
    }

    @Override
    public void verify(String email, String otp) {
        String stored = otpRepository.find(email)
                .orElseThrow(() -> new BusinessRuleException("OTP is invalid or expired"));
        if (!matches(stored, otp)) {
            // Huy ma sau qua nhieu lan sai de khong the do het 10^6 to hop trong thoi gian song cua OTP.
            long attempts = otpRepository.incrementAttempts(email,
                    Duration.ofMinutes(otpProperties.expirationMinutes()));
            if (attempts >= otpProperties.maxAttempts()) {
                otpRepository.delete(email);
                otpRepository.clearAttempts(email);
                throw new BusinessRuleException(
                        "Too many incorrect attempts. Please request a new OTP");
            }
            throw new BusinessRuleException("OTP is invalid or expired");
        }
        User user = userRepository.findByEmail(email);
        user.setEmailVerified(true);
        userRepository.save(user);
        otpRepository.delete(email);
        otpRepository.clearAttempts(email);
    }

    // So sanh theo thoi gian hang so, tranh lo thong tin qua do tre phan hoi.
    private boolean matches(String stored, String provided) {
        if (provided == null) {
            return false;
        }
        return MessageDigest.isEqual(
                stored.getBytes(StandardCharsets.UTF_8),
                provided.getBytes(StandardCharsets.UTF_8));
    }

    // Sinh ma OTP so ngau nhien, dem 0 ben trai cho du do dai cau hinh.
    private String generateOtp(int length) {
        int bound = (int) Math.pow(10, length);
        return String.format("%0" + length + "d", RANDOM.nextInt(bound));
    }
}
