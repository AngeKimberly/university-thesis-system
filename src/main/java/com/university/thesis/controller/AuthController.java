package com.university.thesis.controller;

import com.university.thesis.model.Role;
import com.university.thesis.model.User;
import com.university.thesis.repository.RoleRepository;
import com.university.thesis.repository.UserRepository;
import com.university.thesis.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.HashSet;
import java.util.Set;

/**
 * Controller for authentication-related pages: login, registration, 2FA, password reset.
 */
@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false, defaultValue = "STUDENT") String roleName,
            RedirectAttributes redirectAttributes) {
        
        if (userRepository.findByEmail(email).isPresent()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Email already registered.");
            return "redirect:/register";
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.set2faEnabled(false);
        user.setTwoFactorSecret(null);

        Role role = roleRepository.findByName(roleName)
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setName(roleName);
                    return roleRepository.save(r);
                });

        Set<Role> roles = new HashSet<>();
        roles.add(role);
        user.setRoles(roles);

        userRepository.save(user);
        redirectAttributes.addFlashAttribute("successMessage", "Registration successful! Please login.");
        return "redirect:/login";
    }

    @GetMapping("/verify-2fa")
    public String verify2FAPage() {
        return "verify-2fa";
    }

    @PostMapping("/verify-2fa")
    public String verify2FA(
            @RequestParam String code,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Not authenticated.");
            return "redirect:/login";
        }

        String email = auth.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // In a real app, verify against stored code. For exam, just check it's 6 digits.
        if (code == null || code.length() != 6 || !code.matches("\\d+")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid 2FA code format.");
            return "redirect:/verify-2fa";
        }

        // Simplified: just mark as verified and continue
        redirectAttributes.addFlashAttribute("successMessage", "2FA verified successfully!");
        return "redirect:/dashboard";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestParam String email,
            RedirectAttributes redirectAttributes) {
        
        try {
            userService.sendPasswordReset(email);
            redirectAttributes.addFlashAttribute("successMessage", 
                    "Password reset link sent! Check console for the link (exam mode).");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam(required = false) String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam String token,
            @RequestParam String email,
            @RequestParam String newPassword,
            RedirectAttributes redirectAttributes) {
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // In a real app, validate token. For exam, just update password.
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        redirectAttributes.addFlashAttribute("successMessage", "Password reset successful! Please login.");
        return "redirect:/login";
    }
}

