package com.rateguard;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class RateLimiter {

    private static String key = "rg:tb";

    public Result check(String clientId) {
        try (Jedis j = RedisClient.get()) {
            Result result = Formatter.decode(j.hget(key, clientId));
            return result;
        }
    }
}
