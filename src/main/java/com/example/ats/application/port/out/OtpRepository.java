package com.example.ats.application.port.out;

import java.time.Duration;
import java.util.Optional;

public interface OtpRepository {
    void save(String email, String otp, Duration ttl);
    Optional<String> find(String email);
    void delete(String email);

    /** Tang so lan nhap sai va tra ve tong so lan sau khi tang. */
    long incrementAttempts(String email, Duration ttl);

    void clearAttempts(String email);

    /**
     * Danh dau vua gui OTP. Tra ve {@code true} neu duoc phep gui (khong con trong thoi gian cho),
     * {@code false} neu van dang trong cooldown. Thao tac phai la atomic.
     */
    boolean tryStartResendCooldown(String email, Duration cooldown);
}
