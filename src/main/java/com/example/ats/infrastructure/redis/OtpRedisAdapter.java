package com.example.ats.infrastructure.redis;

import com.example.ats.application.port.out.OtpRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;
import java.util.Optional;

@Repository
public class OtpRedisAdapter implements OtpRepository {
    private static final String KEY_PREFIX = "otp:";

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
}
