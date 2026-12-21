package com.rateguard;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import com.rateguard.redis.RedisClient;

import redis.clients.jedis.Jedis;

public class SlidingWindowLimiter implements RateLimiter {

    private final int limit;
    private final long windowMs;
    public final static String key = "rg:sw:";
    private final static String slidingWindowScript;

    static {
        try (InputStream stream = SlidingWindowLimiter.class.getResourceAsStream("/lua/sliding_window.lua");) {

            if (stream == null) {
                throw new IllegalStateException(
                        "Failed to load sliding window lua script. Path used: /lua/sliding_window.lua");
            }

            slidingWindowScript = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("could not load sliding_window.lua");
        }
    }

    public SlidingWindowLimiter(int limit, long windowMs) {
        this.limit = limit;
        this.windowMs = windowMs;
    }

    @Override
    public Result check(String clientId) {

        try (Jedis j = RedisClient.get()) {

            String clientKey = UUID.randomUUID().toString();
            String setKey = key + clientId;

            String result = (String) j.eval(slidingWindowScript, List.of(setKey),
                    List.of(String.valueOf(windowMs), clientKey, String.valueOf(limit)));

            String[] parts = result.split("\t", 3);

            if (parts.length != 3) {
                throw new IllegalStateException(
                        "Error unexprected data for client(" + clientId + ") values: " + result);
            }

            boolean allowed = parts[0].equals("1");
            int remaining = Integer.parseInt(parts[1]);
            long retryMs = Long.parseLong(parts[2]);

            return new Result(allowed, remaining, retryMs);
        }

    }
}