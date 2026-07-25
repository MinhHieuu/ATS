package com.example.ats.application.port.out;

import java.time.Duration;
import java.util.Optional;

public interface OtpRepository {
    void save(String email, String otp, Duration ttl);
    Optional<String> find(String email);
    void delete(String email);
}
