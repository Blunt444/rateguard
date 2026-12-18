package com.rateguard;

public interface RateLimiter {

    public Result check(String clientId);
    //  {
    //     try (Jedis j = RedisClient.get()) {
    //         Result result = Formatter.decode(j.hget(key, clientId));
    //         return result;
    //     }
    // }
}
