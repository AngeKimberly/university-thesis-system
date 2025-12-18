package com.university.thesis.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class TwoFactorService {

    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generates a random 6-digit code.
     * For the exam: prints the code to the console instead of sending SMS/email.
     */
    public String generateAndLogCode(String email) {
        int code = secureRandom.nextInt(1_000_000);
        String formatted = String.format("%06d", code);
        System.out.println("[2FA] Code for " + email + ": " + formatted);
        return formatted;
    }
}


