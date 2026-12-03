package org.bytefly.core.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class DistributedLockService {

    private final StringRedisTemplate redisTemplate;

    public String tryLock(String key, Duration ttl) {
        String token = UUID.randomUUID().toString();
        Boolean acquired = redisTemplate.opsForValue().setIfAbsent(key, token, ttl);
        return Boolean.TRUE.equals(acquired) ? token : null;
    }

    public void unlock(String key, String token) {
        if (token == null) {
            return;
        }
        String current = redisTemplate.opsForValue().get(key);
        if (token.equals(current)) {
            redisTemplate.delete(key);
        }
    }

    public void withLock(String key, Duration ttl, Runnable action) {
        String token;
        try {
            token = tryLock(key, ttl);
        } catch (RuntimeException exception) {
            log.warn("Distributed lock unavailable, skip this round: {}", key);
            return;
        }
        if (token == null) {
            return;
        }
        try {
            action.run();
        } finally {
            unlock(key, token);
        }
    }
}
