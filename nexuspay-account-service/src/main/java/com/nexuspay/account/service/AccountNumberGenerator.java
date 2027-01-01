package com.nexuspay.account.service;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

@Component
public class AccountNumberGenerator {

    private static final String PREFIX = "NX";
    private final SecureRandom random = new SecureRandom();

    public String next() {
        long number = random.nextLong(1_000_000_000_000L);
        return PREFIX + String.format("%012d", number);
    }
}