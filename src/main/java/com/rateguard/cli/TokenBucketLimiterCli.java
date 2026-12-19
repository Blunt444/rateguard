package com.rateguard.cli;

import com.rateguard.Result;
import com.rateguard.TokenBucketLimiter;
import com.rateguard.redis.RedisClient;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import redis.clients.jedis.Jedis;

@Command(name = "tbl", subcommands = { TokenBucketLimiterCli.Check.class, TokenBucketLimiterCli.Create.class })
public class TokenBucketLimiterCli implements Runnable {

    private static String key = "rg:tb:config";

    @Override
    public void run() {
        System.out.println("Use tbl 'create -c <x> -r <y>' or 'tbl check --id <id>'");
    }

    @Command(name = "create")
    public static class Create implements Runnable {
        @Option(names = { "-c", "--capacity" }, required = true)
        private int capacity;
        @Option(names = { "-r", "--refillPerSecond" }, required = true)
        private double refillPerSecond;

        @Override
        public void run() {

            if (capacity <= 0) {
                System.out.println("Capacity must be atleast 1.");
                return;
            }

            if (refillPerSecond <= 0) {
                System.out.println("Refill per second must be atleast greater than 0.");
                return;
            }

            try (Jedis j = RedisClient.get()) {
                j.hset(key, "capacity", String.valueOf(capacity));
                j.hset(key, "refillPerSecond", String.valueOf(refillPerSecond));
            }
        }

    }

    @Command(name = "check")
    public static class Check implements Runnable {

        // @ParentCommand
        // private TokenBucketLimiterCli parent;

        @Option(names = { "-i", "--id" }, required = true)
        private String clientId;

        private TokenBucketLimiter tbl() {
            try (Jedis j = RedisClient.get()) {

                String capacityString = j.hget(key, "capacity");
                String refillString = j.hget(key, "refillPerSecond");

                if (capacityString == null || refillString == null) {
                    return null;
                }

                int capacity = Integer.parseInt(capacityString);
                double refillPerSecond = Double.parseDouble(refillString);

                return new TokenBucketLimiter(capacity, refillPerSecond);
            }
        }

        @Override
        public void run() {
            if (clientId.isBlank()) {
                System.out.println("Client id is blank");
                return;
            }

            // if (parent.tbl == null) {
            // System.out.println(
            // "Create a token bucket with a capacity and refill per second before running
            // the check");
            // return;
            // }

            // Result result = parent.tbl.check(clientId);

            TokenBucketLimiter tbl = tbl();

            if (tbl == null) {
                System.out.println(
                        "Create a token bucket with a capacity and refill per second before running the check");
                return;
            }

            Result result = tbl.check(clientId);

            long retry = Math.ceilDiv(result.retryAfterMs(), 1000);

            System.out.println("Client: " + clientId + " " + (result.allowed() ? "Allowed" : "Blocked") + " Left: "
                    + result.remaining() + (!result.allowed() ? (" Retry in " + retry + "s") : ""));
        }
    }

}
