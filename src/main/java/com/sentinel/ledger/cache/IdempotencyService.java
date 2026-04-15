package com.sentinel.ledger.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class IdempotencyService {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    private static final String KEY_PREFIX = "idempotency:";
    private static final Duration TTL = Duration.ofHours(24);

    private final RedisTemplate<String, String> redisTemplate;

    public IdempotencyService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean exists(String idempotencyKey) {
        String fullKey = KEY_PREFIX + idempotencyKey;
        boolean found = Boolean.TRUE.equals(redisTemplate.hasKey(fullKey));
        if (found) {
            log.debug("Idempotency key already exists: {}", idempotencyKey);
        }
        return found;
    }

    public void markProcessed(String idempotencyKey, UUID transactionId) {
        String fullKey = KEY_PREFIX + idempotencyKey;
        redisTemplate.opsForValue().set(fullKey, transactionId.toString(), TTL);
        log.debug("Marked idempotency key as processed: {} -> {}", idempotencyKey, transactionId);
    }
}