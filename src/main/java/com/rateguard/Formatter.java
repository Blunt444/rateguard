package com.rateguard;

public class Formatter {
    public static Result decode(String encoded) {
        String[] parts = encoded.split("\t", 3);
        return new Result(parts[0].equals("true"), Integer.parseInt(parts[1]), Long.parseLong(parts[2]));
    }

    public static String encode() {
        return "";
    }
}
