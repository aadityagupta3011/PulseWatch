package com.pulsewatch.api.security;

import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisTokenBucketRateLimiter {

    private static final DefaultRedisScript<List> TOKEN_BUCKET_SCRIPT = new DefaultRedisScript<>("""
            local key = KEYS[1]
            local capacity = tonumber(ARGV[1])
            local refillPerMinute = tonumber(ARGV[2])
            local now = tonumber(ARGV[3])
            local state = redis.call('HMGET', key, 'tokens', 'lastRefillAt')
            local tokens = tonumber(state[1]) or capacity
            local lastRefillAt = tonumber(state[2]) or now
            local refillPerMillis = refillPerMinute / 60000
            local refilled = math.min(capacity, tokens + ((now - lastRefillAt) * refillPerMillis))
            local allowed = 0
            local remaining = refilled
            if refilled >= 1 then
              allowed = 1
              remaining = refilled - 1
            end
            redis.call('HMSET', key, 'tokens', remaining, 'lastRefillAt', now)
            redis.call('EXPIRE', key, 600)
            local retryAfter = 0
            if allowed == 0 then
              retryAfter = math.max(1, math.ceil((1 - remaining) / refillPerMillis / 1000))
            end
            return {allowed, math.floor(remaining), retryAfter}
            """, List.class);

    private final StringRedisTemplate stringRedisTemplate;

    public RateLimitDecision consume(String key, long capacity, long refillPerMinute) {
        List result = stringRedisTemplate.execute(
                TOKEN_BUCKET_SCRIPT,
                List.of("rate-limit:" + key),
                String.valueOf(capacity),
                String.valueOf(refillPerMinute),
                String.valueOf(Instant.now().toEpochMilli()));
        if (result == null || result.size() < 3) {
            return new RateLimitDecision(true, capacity, 0);
        }
        long allowed = Long.parseLong(result.get(0).toString());
        long remaining = Long.parseLong(result.get(1).toString());
        long retryAfter = Long.parseLong(result.get(2).toString());
        return new RateLimitDecision(allowed == 1, remaining, retryAfter);
    }
}
