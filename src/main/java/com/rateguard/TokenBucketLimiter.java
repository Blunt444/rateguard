package com.rateguard;

import java.util.List;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class TokenBucketLimiter implements RateLimiter {

    private final int capacity;
    private final double refillPerSecond;
    public final static String key = "rg:tb:";

    public TokenBucketLimiter(int capacity, double refillPerSecond) {
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
    }

    @Override
    public Result check(String clientId) {
        try (Jedis j = RedisClient.get()) {

            String clientKey = key + clientId;

            List<String> time = j.time();
            long seconds = Long.parseLong(time.get(0));
            long micro = Long.parseLong(time.get(1));
            double currSecond = seconds + micro / 1_000_000.0;

            String tokensString = j.hget(clientKey, "tokens");
            String lastRefillString = j.hget(key + clientId, "lastRefill");

            if (tokensString == null && lastRefillString == null) {
                j.hset(clientKey, "tokens", String.valueOf((capacity - 1)));
                j.hset(clientKey, "lastRefill", String.valueOf(currSecond));
                return new Result(true, capacity - 1, 0);
            }

            double lastRefill = Double.parseDouble(lastRefillString);
            double tokens = Double.parseDouble(tokensString);

            double elapsed = currSecond - lastRefill;
            tokens = Math.min(tokens + elapsed * refillPerSecond, capacity);

            boolean allowed = false;
            long retryAfterMs = 0;
            if (tokens >= 1) {
                allowed = true;
                tokens -= 1;
            } else {
                retryAfterMs = (long) Math.ceil((1 - tokens) / refillPerSecond * 1000);
            }

            j.hset(clientKey, "tokens", String.valueOf(tokens));
            j.hset(clientKey, "lastRefill", String.valueOf(currSecond));

            return new Result(allowed, (int) tokens, retryAfterMs);
        }
    }
}
