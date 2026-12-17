package com.rateguard.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

public class RedisClient {
    private final static JedisPool pool = new JedisPool("localhost", 6379);

    public static Jedis get() {
        return pool.getResource();
    }

    public static void close() {
        if (pool != null && !pool.isClosed())
            pool.close();
    }
}
