package com.university.thesis.service;

import com.university.thesis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    /**
     * Generates a token and "sends" a mock email by printing to the console.
     */
    public String sendPasswordReset(String email) {
        userRepository.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("No user found for email: " + email));

        String token = UUID.randomUUID().toString();
        System.out.println("[MAIL] Password reset requested for: " + email);
        System.out.println("[MAIL] Reset token: " + token);
        System.out.println("[MAIL] Reset link: http://localhost:8080/reset-password?token=" + token);
        return token;
    }
}


