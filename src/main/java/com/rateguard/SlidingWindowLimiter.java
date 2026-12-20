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

            String clientKey = clientId + ":" + UUID.randomUUID();

            List<String> time = j.time();
            long seconds = Long.parseLong(time.get(0));
            long micro = Long.parseLong(time.get(1));

            long present = (seconds * 1000) + (micro / 1000);

            long past = present - windowMs;

            List<String> clientIds = j.zrange(key, past, present);

            int count = 0;
            long firstOccurence = -1;
            for (String client : clientIds) {
                String[] parts = client.split(":", 2);
                if (clientId.equals(parts[1])) {
                    if (firstOccurence == -1)
                        firstOccurence = Math.round(j.zscore(key, client));
                    count++;
                }
            }

            long retryMs = 0;
            boolean allowed = false;

            if (count >= limit) {
                long refillMs = Math.ceilDiv(windowMs, limit);
                retryMs = Math.max(firstOccurence + refillMs, refillMs);
                allowed = false;
            } else {
                j.zadd(key, present, clientKey);
                allowed = true;
                return new Result(true, limit - count - 1, retryMs);
            }

            j.zremrangeByScore(key, "-inf", "(" + past);
            return new Result(allowed, Math.max(limit - count - 1, 0), retryMs);
        }

    }
}