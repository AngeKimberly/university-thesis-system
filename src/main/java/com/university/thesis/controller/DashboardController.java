package com.university.thesis.controller;

import com.university.thesis.repository.DepartmentRepository;
import com.university.thesis.repository.ThesisRepository;
import com.university.thesis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for dashboard page showing summary statistics.
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserRepository userRepository;
    private final ThesisRepository thesisRepository;
    private final DepartmentRepository departmentRepository;
    // Note: We don't need ReviewRepository anymore for the count

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        long totalUsers = userRepository.count();
        long totalTheses = thesisRepository.count();
        long totalDepartments = departmentRepository.count();
        
        // --- FIX IS HERE ---
        // Instead of counting review comments, we count Theses with status "PENDING"
        long pendingReviews = thesisRepository.countByStatus("PENDING"); 

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalTheses", totalTheses);
        model.addAttribute("totalDepartments", totalDepartments);
        model.addAttribute("pendingReviews", pendingReviews);
        
        return "dashboard";
    }
}