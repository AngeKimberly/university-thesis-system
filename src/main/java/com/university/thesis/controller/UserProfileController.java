package com.university.thesis.controller;

import com.university.thesis.model.User;
import com.university.thesis.repository.UserRepository;
import com.university.thesis.service.TwoFactorService;
import com.university.thesis.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Controller for user profile management.
 */
@Controller
@RequiredArgsConstructor
public class UserProfileController {

    private final UserRepository userRepository;
    private final TwoFactorService twoFactorService;

    @GetMapping("/profile")
    public String profilePage(Model model) {
        String email = SecurityUtil.currentEmail();
        if (email == null) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        model.addAttribute("user", user);
        return "user-profile";
    }

    @PostMapping("/profile/toggle-2fa")
    public String toggle2FA(RedirectAttributes redirectAttributes) {
        String email = SecurityUtil.currentEmail();
        if (email == null) {
            return "redirect:/login";
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (!user.is2faEnabled()) {
            // Enable 2FA: generate secret and code
            String code = twoFactorService.generateAndLogCode(email);
            user.set2faEnabled(true);
            user.setTwoFactorSecret(code); // Simplified: store code as secret
            redirectAttributes.addFlashAttribute("successMessage", 
                    "2FA enabled! Code: " + code + " (check console)");
        } else {
            // Disable 2FA
            user.set2faEnabled(false);
            user.setTwoFactorSecret(null);
            redirectAttributes.addFlashAttribute("successMessage", "2FA disabled.");
        }

        userRepository.save(user);
        return "redirect:/profile";
    }
}

