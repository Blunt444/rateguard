package com.rateguard;


import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class RedisTest {
    @Test
    public void checkRedis(){
        try(Jedis j = RedisClient.get()){
            assertEquals("PONG", j.ping());
        } 
    }
}
