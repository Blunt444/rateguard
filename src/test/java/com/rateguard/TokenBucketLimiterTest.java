package com.rateguard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class TokenBucketLimiterTest {

    @BeforeEach
    void clean() {
        try (Jedis j = RedisClient.get()) {
            j.del(TokenBucketLimiter.key);
        }
    }

    @Test
    public void tokenBucket() {
        TokenBucketLimiter tbl = new TokenBucketLimiter(5, 1);
        Result result = tbl.check("blunt");
        assertTrue(result.allowed());
        assertEquals(4, result.remaining());
        result = tbl.check("blunt");
        assertEquals(3, result.remaining());
    }
}
