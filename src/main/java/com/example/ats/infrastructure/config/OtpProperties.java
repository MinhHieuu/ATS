package com.example.ats.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "otp")
public record OtpProperties(
        int expirationMinutes,
        int length,
        // So lan nhap sai toi da truoc khi OTP bi huy (chong do vet ma 6 chu so).
        int maxAttempts,
        // Khoang cho toi thieu giua 2 lan xin gui lai OTP (chong spam mail).
        int resendCooldownSeconds
) {
}
