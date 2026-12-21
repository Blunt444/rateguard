package com.rateguard;

import java.util.List;
import java.util.UUID;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class SlidingWindowLimiter implements RateLimiter {

    private final int limit;
    private final long windowMs;
    public final static String key = "rg:sw:";

    public SlidingWindowLimiter(int limit, long windowMs) {
        this.limit = limit;
        this.windowMs = windowMs;
    }

    @Override
    public Result check(String clientId) {

        try (Jedis j = RedisClient.get()) {

            String clientKey = UUID.randomUUID().toString();
            String setKey = key + clientId;

            List<String> time = j.time();
            long seconds = Long.parseLong(time.get(0));
            long micro = Long.parseLong(time.get(1));

            long present = (seconds * 1000) + (micro / 1000);

            long past = present - windowMs;

            j.zremrangeByScore(setKey, "-inf", "(" + past);

            long count = j.zcard(setKey);
            long retryMs = 0;
            boolean allowed = false;

            if (count >= limit) {
                retryMs = (long) j.zrangeWithScores(setKey, 0, 0).get(0).getScore() + windowMs - present + 1;
                allowed = false;
            } else {
                j.zadd(setKey, present, clientKey);
                allowed = true;
            }

            int pad = 10;
            long expireIn = Math.ceilDiv(windowMs, 1000) + pad;
            j.expire(setKey, expireIn);

            return new Result(allowed, Math.max((int) (limit - count - 1), 0), retryMs);
        }

    }
}