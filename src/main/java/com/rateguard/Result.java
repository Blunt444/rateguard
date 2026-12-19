package com.rateguard;

public record Result(boolean allowed,int remaining,long retryAfterMs){}
