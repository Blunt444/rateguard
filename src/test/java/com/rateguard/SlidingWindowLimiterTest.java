package com.rateguard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class SlidingWindowLimiterTest {
    @BeforeEach
    void clear() {
        try (Jedis j = RedisClient.get()){
            j.del(SlidingWindowLimiter.key + "blunt");
            j.del(SlidingWindowLimiter.key + "ven");
        }
    }

    @Test
    void windowTest() throws InterruptedException{
        String clientId1 = "blunt";
        SlidingWindowLimiter swl = new SlidingWindowLimiter(3, 3000);

        Result result = swl.check(clientId1);
        assertTrue(result.allowed());
        assertEquals(2, result.remaining());

        Thread.sleep(100);

        result = swl.check(clientId1);
        assertTrue(result.allowed());
        assertEquals(1, result.remaining());

        Thread.sleep(100);

        result = swl.check(clientId1);
        assertTrue(result.allowed());
        assertEquals(0, result.remaining());

        Thread.sleep(100);

        result = swl.check(clientId1);
        assertFalse(result.allowed());
        assertEquals(0, result.remaining());
        assertTrue(result.retryAfterMs() > 0);
        assertTrue(result.retryAfterMs() <= 2701);

        Thread.sleep(3001);

        result = swl.check(clientId1);
        assertTrue(result.allowed());
        assertEquals(2, result.remaining());
    }
}
