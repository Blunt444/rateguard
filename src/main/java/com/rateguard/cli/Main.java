package com.rateguard.cli;

import java.util.Scanner;

import com.rateguard.redis.RedisClient;

import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "rateguard", subcommands = {TokenBucketLimiterCli.class})
public class Main {
    public static Scanner sc = new Scanner(System.in);
    public static void main(String[] args){

        CommandLine cmd = new CommandLine(new Main());
        
        while(true){
            
            System.out.print("rateguard> ");
            
            String command = sc.nextLine();
            
            if(command.isBlank()) continue;
            if(command.equalsIgnoreCase("exit") && command.equalsIgnoreCase("quit")) break;
            
            cmd.execute(command.split(" "));
        }

        RedisClient.close();
    }
}
