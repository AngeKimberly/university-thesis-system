package com.university.thesis.controller;

import com.university.thesis.model.Thesis;
import com.university.thesis.model.User;
import com.university.thesis.repository.ReviewRepository;
import com.university.thesis.repository.ThesisRepository;
import com.university.thesis.repository.UserRepository;
import com.university.thesis.service.ThesisService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class ThesisController {

    private final ThesisService thesisService;
    private final ThesisRepository thesisRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;

    // --- FIX: Home Page with Pagination ---
    @GetMapping("/")
    public String index(
            @RequestParam(defaultValue = "0") int page, 
            Model model) {
        
        // 1. We set size to 5 so pagination buttons appear
        // 2. We sort by ID ASC so Thesis #1 is at the top
        Pageable pageable = PageRequest.of(page, 5, Sort.by("id").ascending());
        
        Page<Thesis> thesisPage = thesisRepository.findAll(pageable);
        
        model.addAttribute("theses", thesisPage);
        
        return "index";
    }

    @GetMapping("/upload")
    public String showUploadForm() {
        return "upload";
    }

    @PostMapping("/upload")
    public String uploadThesis(@RequestParam String title,
                               @RequestParam String studentName,
                               @RequestParam String abstractText,
                               RedirectAttributes redirectAttributes) {

        String email = (studentName == null || studentName.isBlank())
                ? "anonymous@university.edu"
                : studentName.trim().toLowerCase().replace(" ", ".") + "@university.edu";

        User author = userRepository.findByEmail(email)
                .orElseGet(() -> {
                    User newUser = new User();
                    newUser.setEmail(email);
                    newUser.setPassword(passwordEncoder.encode("password"));
                    newUser.set2faEnabled(false);
                    return userRepository.save(newUser);
                });

        Thesis thesis = new Thesis(title, abstractText, author);
        thesisService.save(thesis);
        
        redirectAttributes.addFlashAttribute("successMessage", "Thesis uploaded successfully!");
        return "redirect:/theses";
    }

    @GetMapping("/theses")
    public String listTheses(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("id").ascending());
        Page<Thesis> thesisPage;

        if (query != null && !query.isEmpty()) {
            thesisPage = thesisRepository.searchByTitleOrAuthor(query, pageable);
        } else {
            thesisPage = thesisRepository.findAll(pageable);
        }

        model.addAttribute("theses", thesisPage);
        model.addAttribute("query", query != null ? query : "");
        model.addAttribute("currentPage", page);
        
        return "thesis-list";
    }

    @GetMapping("/theses/{id}")
    public String viewThesis(@PathVariable Long id, Model model) {
        Thesis thesis = thesisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Thesis not found: " + id));

        var reviews = reviewRepository.findByThesis(thesis);

        model.addAttribute("thesis", thesis);
        model.addAttribute("reviews", reviews);
        return "thesis-detail";
    }

    @PostMapping("/thesis/{id}/promote")
    public String promoteThesis(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Thesis thesis = thesisService.promoteState(id);
            redirectAttributes.addFlashAttribute("successMessage", "Promoted to " + thesis.getStatus());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/"; // Stays on home page logic
    }

    // --- 1. DELETE FEATURE (The 'D' in CRUD) ---
    @PostMapping("/thesis/{id}/delete")
    public String deleteThesis(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            thesisRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Thesis deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Could not delete thesis.");
        }
        return "redirect:/theses";
    }

    // --- 2. EDIT FORM (The 'U' in CRUD - Step 1) ---
    @GetMapping("/thesis/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Thesis thesis = thesisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid thesis Id:" + id));
        model.addAttribute("thesis", thesis);
        return "edit-thesis"; // We will create this HTML file next
    }

    // --- 3. SAVE UPDATES (The 'U' in CRUD - Step 2) ---
    @PostMapping("/thesis/{id}/update")
    public String updateThesis(@PathVariable Long id, 
                               @RequestParam String title, 
                               @RequestParam String abstractText,
                               RedirectAttributes redirectAttributes) {
        Thesis thesis = thesisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid thesis Id:" + id));
        
        // Update the fields
        thesis.setTitle(title);
        thesis.setAbstractText(abstractText);
        
        // Save using Repository
        thesisRepository.save(thesis);
        
        redirectAttributes.addFlashAttribute("successMessage", "Thesis updated successfully!");
        return "redirect:/theses";
    }
}