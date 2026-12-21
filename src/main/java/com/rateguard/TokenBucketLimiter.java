package com.rateguard;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class TokenBucketLimiter implements RateLimiter {

    private final int capacity;
    private final double refillPerSecond;
    public final static String key = "rg:tb:";
    private final static String tokenBucketScript;

    static {
        try (InputStream stream = TokenBucketLimiter.class.getResourceAsStream("/lua/token_bucket.lua");){
             
            if (stream == null) {
                throw new IllegalStateException("Failed to load token_bucket.lua. Path used: /lua/token_bucket.lua");
            }

            tokenBucketScript = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            // System.out.println("Error: " + e.getMessage());
            throw new ExceptionInInitializerError("could not load token_bucket.lua");
        }
    }

    public TokenBucketLimiter(int capacity, double refillPerSecond) {
        this.capacity = capacity;
        this.refillPerSecond = refillPerSecond;
    }

    @Override
    public Result check(String clientId) {
        try (Jedis j = RedisClient.get()) {

            String clientKey = key + clientId;

            String result = (String) j.eval(tokenBucketScript, List.of(clientKey),
                    List.of(String.valueOf(capacity), String.valueOf(refillPerSecond)));

            String[] parts = result.split("\t", 3);

            if (parts.length != 3) {
                throw new IllegalStateException("Error: unexpected data for client(" + clientId + ") values: " + result);
            }

            boolean allowed = parts[0].equals("1");
            int tokens = (int) Double.parseDouble(parts[1]);
            long retryAfterMs = (long) Double.parseDouble(parts[2]);

            return new Result(allowed, tokens, retryAfterMs);
        }
    }
}
