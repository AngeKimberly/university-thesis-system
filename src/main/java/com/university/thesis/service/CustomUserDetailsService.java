package com.university.thesis.service;

import com.university.thesis.model.Role;
import com.university.thesis.model.User;
import com.university.thesis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // <--- 1. IMPORT THIS

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional // <--- 2. ADD THIS ANNOTATION HERE
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Debug print to confirm the code is running
        System.out.println(">>> ATTEMPTING LOGIN FOR: " + username);

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(toAuthorities(user.getRoles()))
                .accountLocked(false)
                .disabled(false)
                .build();
    }

    private static Collection<? extends GrantedAuthority> toAuthorities(Set<Role> roles) {
        return roles.stream()
                .map(Role::getName)
                .map(String::trim)
                .map(String::toUpperCase)
                .map(r -> r.startsWith("ROLE_") ? r : "ROLE_" + r)
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }
}