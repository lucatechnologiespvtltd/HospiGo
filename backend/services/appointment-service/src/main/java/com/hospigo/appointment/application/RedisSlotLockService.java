package com.hospigo.appointment.application;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

@Service
public class RedisSlotLockService {
    private final StringRedisTemplate redisTemplate;
    private final RedisScript<Long> releaseLockScript;
    private final Duration lockTtl;

    public RedisSlotLockService(
            StringRedisTemplate redisTemplate,
            RedisScript<Long> releaseLockScript,
            @Value("${hospigo.appointment.slot-lock-ttl:PT30S}") Duration lockTtl
    ) {
        this.redisTemplate = redisTemplate;
        this.releaseLockScript = releaseLockScript;
        this.lockTtl = lockTtl;
    }

    public Optional<String> acquire(UUID slotId) {
        String key = key(slotId);
        String token = UUID.randomUUID().toString();
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, token, lockTtl);
        if (Boolean.TRUE.equals(acquired)) {
            return Optional.of(token);
        }
        return Optional.empty();
    }

    public void release(UUID slotId, String token) {
        redisTemplate.execute(releaseLockScript, List.of(key(slotId)), token);
    }

    private String key(UUID slotId) {
        return "hospigo:appointment:slot-lock:" + slotId;
    }
}
