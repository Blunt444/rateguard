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
            for(String client : clientIds){
                String[] parts = client.split(":", 2);
                if(clientId.equals(parts[1])){
                    if(firstOccurence == -1) firstOccurence = Math.round(j.zscore(key, client));
                    count++;
                }
            }

            if(count > limit){
                long retryMs = Math.ceilDiv(Math.min(1, limit), windowMs);
                return new Result(false, 0, );
            }

        }

        return new Result(true, 0, 0);
    }
}