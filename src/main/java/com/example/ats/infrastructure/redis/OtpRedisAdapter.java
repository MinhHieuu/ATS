package com.example.ats.infrastructure.redis;

import com.example.ats.application.port.out.OtpRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;

@Repository
public class OtpRedisAdapter implements OtpRepository {
    private static final String KEY_PREFIX = "otp:";
    private static final String ATTEMPTS_PREFIX = "otp:attempts:";
    private static final String COOLDOWN_PREFIX = "otp:cooldown:";

    private final StringRedisTemplate redisTemplate;

    public OtpRedisAdapter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void save(String email, String otp, Duration ttl) {
        // TTL cua Redis tu dong xoa key khi het han, khong can scheduler don dep.
        redisTemplate.opsForValue().set(KEY_PREFIX + email, otp, ttl);
    }

    @Override
    public Optional<String> find(String email) {
        return Optional.ofNullable(redisTemplate.opsForValue().get(KEY_PREFIX + email));
    }

    @Override
    public void delete(String email) {
        redisTemplate.delete(KEY_PREFIX + email);
    }

    @Override
    public long incrementAttempts(String email, Duration ttl) {
        String key = ATTEMPTS_PREFIX + email;
        Long attempts = redisTemplate.opsForValue().increment(key);
        // Dat TTL o lan tang dau tien de bo dem tu het han cung OTP.
        if (attempts != null && attempts == 1L) {
            redisTemplate.expire(key, ttl);
        }
        return attempts != null ? attempts : 0L;
    }

    @Override
    public void clearAttempts(String email) {
        redisTemplate.delete(ATTEMPTS_PREFIX + email);
    }

    @Override
    public boolean tryStartResendCooldown(String email, Duration cooldown) {
        // setIfAbsent la atomic: chi mot request dat duoc key, cac request con lai bi tu choi.
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(COOLDOWN_PREFIX + email, "1", cooldown);
        return Boolean.TRUE.equals(acquired);
    }
}
