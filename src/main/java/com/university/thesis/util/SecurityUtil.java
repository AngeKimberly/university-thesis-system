package com.university.thesis.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {

    private SecurityUtil() {}

    public static String currentEmail() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return null;
        }
        return auth.getName();
    }

    public static boolean hasRole(String role) {
        String normalized = role == null ? "" : role.trim().toUpperCase();
        String needed = normalized.startsWith("ROLE_") ? normalized : "ROLE_" + normalized;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        for (GrantedAuthority a : auth.getAuthorities()) {
            if (needed.equalsIgnoreCase(a.getAuthority())) {
                return true;
            }
        }
        return false;
    }
}


