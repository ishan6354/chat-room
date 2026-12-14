package com.stranger.chatapp.service;

import com.stranger.chatapp.exception.RateLimitExceededException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimitService {

    private final StringRedisTemplate stringRedisTemplate;
    private final int messagePerMinute;
    private final ConcurrentHashMap<String, AtomicInteger> localFallback =
            new ConcurrentHashMap<>();

    public RateLimitService(
            StringRedisTemplate stringRedisTemplate,
            @Value("${chathub.rate-limit.messages-per-minute}")
            int messagePerMinute) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.messagePerMinute = messagePerMinute;
    }

    public void checkMessageSend(UUID userId) {

        Instant now = Instant.now();

        long minute = now.getEpochSecond() / 60;

        String key = "rate:message:" + userId + ":" + minute;

        long count;

        try {
            var redisCount = stringRedisTemplate.opsForValue().increment(key);

            if (redisCount == null) {
                throw new IllegalStateException(
                        "Could not increment Redis rate-limit counter"
                );
            }

            if (redisCount == 1) {

                stringRedisTemplate.expire(
                        key,
                        Duration.ofMinutes(2)
                );
            }

            count = redisCount;
        } catch (DataAccessException redisUnavailable) {
            localFallback.keySet().removeIf(existing ->
                    !existing.endsWith(":" + minute));

            count = localFallback.computeIfAbsent(key, ignored -> new AtomicInteger())
                    .incrementAndGet();
        }

        if (count > messagePerMinute) {
            throw new RateLimitExceededException(
                    "Message rate limit exceeded"
            );
        }
    }
}
