package com.rateguard.cli;

import com.rateguard.Result;
import com.rateguard.SlidingWindowLimiter;
import com.rateguard.redis.RedisClient;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import redis.clients.jedis.Jedis;

@Command(name = "swl", subcommands = { SlidingWindowLimiterCli.Check.class, SlidingWindowLimiterCli.Create.class })
public class SlidingWindowLimiterCli implements Runnable {

    private static String key = "rg:config:swl:";

    @Command(name = "check")
    public static class Check implements Runnable {

        @Option(names = { "-i", "--id" }, required = true)
        String clientId;

        private SlidingWindowLimiter swl() {
            try (Jedis j = RedisClient.get()) {
                String limitString = j.hget(key, "limit");
                String windowMsString = j.hget(key, "windowMs");

                if (limitString == null || windowMsString == null) {
                    return null;
                }

                return new SlidingWindowLimiter(Integer.parseInt(limitString), Long.parseLong(windowMsString));
            }
        }

        @Override
        public void run() {
            if (clientId.isBlank()) {
                System.out.println("Client Id is blank");
                return;
            }

            SlidingWindowLimiter swl = swl();
            if (swl == null) {
                System.out.println(
                        "Create a Sliding window limiter with limit and window period before running the check");
                return;
            }

            Result result = swl.check(clientId);
            long retry = Math.ceilDiv(result.retryAfterMs(), 1000);

            System.out.println("Client: " + clientId + " " + (result.allowed() ? "Allowed" : "Blocked") + " Left: "
                    + result.remaining() + (!result.allowed() ? (" Retry in " + retry + "s") : ""));

        }
    }

    @Command(name = "create")
    public static class Create implements Runnable {

        @Option(names = { "-l", "--limit" }, required = true)
        int limit;
        @Option(names = { "-w", "--windowMs" }, required = true)
        long windowMs;

        @Override
        public void run() {
            if (limit <= 0) {
                System.out.println("Limit must be atleast 1.");
                return;
            }

            if (windowMs <= 0) {
                System.out.println("Window period must be greater than 0");
                return;
            }

            try (Jedis j = RedisClient.get()) {
                j.hset(key, "limit", String.valueOf(limit));
                j.hset(key, "windowMs", String.valueOf(windowMs));

                System.out.println("Created a slinding window limiter with limit: " + limit + " window period: "
                        + windowMs + "ms");
            }
        }
    }

    @Override
    public void run() {
        System.out.println("Use swl create -l <x> -w <ms> or swl check --id <clientID>");
    }

}
