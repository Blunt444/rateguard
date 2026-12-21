package com.rateguard.cli;

import java.util.Scanner;
import java.util.regex.Pattern;

import com.rateguard.redis.RedisClient;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "rateguard", subcommands = { TokenBucketLimiterCli.class, SlidingWindowLimiterCli.class })
public class Main {
    public static Scanner sc = new Scanner(System.in);
    private static Pattern pattern = Pattern.compile("\\s+");

    public static void main(String[] args) {

        CommandLine cmd = new CommandLine(new Main());

        try {
            while (true) {
                System.out.print("rateguard> ");

                if(!sc.hasNextLine()) break;

                String command = sc.nextLine().trim();

                if (command.isBlank())
                    continue;
                if (command.equalsIgnoreCase("exit") || command.equalsIgnoreCase("quit"))
                    break;

                cmd.execute(pattern.split(command));
            }
        } finally {
            RedisClient.close();
        }

    }
}
