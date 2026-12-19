package com.rateguard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class TokenBucketLimiterTest {

    @BeforeEach
    void clean() {
        try (Jedis j = RedisClient.get()) {
            j.del(TokenBucketLimiter.key + "blunt");
            j.del(TokenBucketLimiter.key + "ven");
            j.del(TokenBucketLimiter.key + "timetolive");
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

    @Test
    public void blockedClientGetsInAfterRefill() throws InterruptedException {
        TokenBucketLimiter tbl = new TokenBucketLimiter(2, 10);

        Result result = tbl.check("ven");
        assertTrue(result.allowed());
        assertEquals(1, result.remaining());

        result = tbl.check("ven");
        assertTrue(result.allowed());
        assertEquals(0, result.remaining());

        result = tbl.check("ven");
        assertFalse(result.allowed());
        assertEquals(0, result.remaining());

        Thread.sleep(200);

        result = tbl.check("ven");
        assertTrue(result.allowed());
        assertEquals(1, result.remaining());
    }

    @Test
    public void ttlCheck() {
        TokenBucketLimiter tbl = new TokenBucketLimiter(2, 1);

        tbl.check("timetolive");

        try (Jedis j = RedisClient.get()) {

            long ttl = j.ttl(TokenBucketLimiter.key + "timetolive");
            assertTrue(ttl > 0);
            assertTrue(ttl <= 62);
        }
    }

    @Test
    public void oneBucketPerClient() {
        TokenBucketLimiter tbl = new TokenBucketLimiter(1, 0.1);

        Result result = tbl.check("blunt");
        assertTrue(result.allowed());
        result = tbl.check("blunt");
        assertFalse(result.allowed());

        result = tbl.check("ven");
        assertTrue(result.allowed());
    }
}
