package com.sentinel.ledger.config;


import com.sentinel.ledger.cache.IdempotencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
public class RedisConfig {

    private final RedisTemplate<String,String> template;

    public RedisConfig() {
        this.template = new RedisTemplate<>();
    }

    private static final String Key_PREFIX = "idempotency:";
    private static final Duration TTL = Duration.ofHours(24);
    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    public boolean exists(String idempotencyKey){
        String fullKey = Key_PREFIX + idempotencyKey;
        boolean found = Boolean.TRUE.equals(template.hasKey(fullKey));
        if (found){
        log.debug("Idempotency key already exists: {}", idempotencyKey);}
        return found;

    }
    public void markProcessed(String idempotencyKey, UUID transactionId){
        String fullKey = Key_PREFIX + idempotencyKey;
        template.opsForValue().set(fullKey, transactionId.toString(), TTL);
        log.debug("Marked idempotency key as processed: {} -> {}", idempotencyKey, transactionId);
    }


}
