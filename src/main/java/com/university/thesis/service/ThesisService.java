package com.university.thesis.service;

import com.university.thesis.model.Thesis;
import com.university.thesis.repository.ThesisRepository;
import com.university.thesis.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing Thesis entities and state transitions.
 * Implements business logic using the State Design Pattern.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ThesisService {

    private final ThesisRepository thesisRepository;

    /**
     * Saves a thesis entity.
     * 
     * @param thesis the thesis to save
     * @return the saved thesis
     */
    public Thesis save(Thesis thesis) {
        return thesisRepository.save(thesis);
    }

    /**
     * Retrieves all theses.
     * 
     * @return list of all theses
     */
    @Transactional(readOnly = true)
    public List<Thesis> findAll() {
        // Keep existing method for UI; enforce RBAC by filtering at source when possible.
        if (SecurityUtil.hasRole("ADMIN")) {
            return thesisRepository.findAll();
        }
        String email = SecurityUtil.currentEmail();
        if (email == null) {
            return List.of();
        }
        // Non-admin: return only own theses
        return thesisRepository.findByAuthorEmail(email, Pageable.unpaged()).getContent();
    }

    /**
     * Paginated retrieval of theses (RBAC-aware).
     * ADMIN: sees all. STUDENT: sees only their own theses.
     */
    @Transactional(readOnly = true)
    public Page<Thesis> findAll(Pageable pageable) {
        if (SecurityUtil.hasRole("ADMIN")) {
            return thesisRepository.findAll(pageable);
        }
        String email = SecurityUtil.currentEmail();
        if (email == null) {
            return Page.empty(pageable);
        }
        return thesisRepository.findByAuthorEmail(email, pageable);
    }

    /**
     * Search theses by title or author name (RBAC-aware).
     * ADMIN: searches all theses. STUDENT: searches only their own theses.
     */
    @Transactional(readOnly = true)
    public Page<Thesis> search(String query, Pageable pageable) {
        if (query == null || query.trim().isEmpty()) {
            return findAll(pageable);
        }
        String searchQuery = query.trim();
        if (SecurityUtil.hasRole("ADMIN")) {
            return thesisRepository.searchByTitleOrAuthor(searchQuery, pageable);
        }
        String email = SecurityUtil.currentEmail();
        if (email == null) {
            return Page.empty(pageable);
        }
        return thesisRepository.searchByTitleOrAuthorForUser(email, searchQuery, pageable);
    }

    /**
     * Finds a thesis by its ID.
     * 
     * @param id the thesis ID
     * @return Optional containing the thesis if found
     */
    @Transactional(readOnly = true)
    public Optional<Thesis> findById(Long id) {
        return thesisRepository.findById(id);
    }

    /**
     * Promotes the thesis to the next state using the State Design Pattern.
     * 
     * @param id the thesis ID
     * @return the updated thesis
     * @throws IllegalArgumentException if thesis not found
     * @throws IllegalStateException if state transition is not allowed
     */
    public Thesis promoteState(Long id) {
        Thesis thesis = thesisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Thesis not found with id: " + id));

        ensureCanAccess(thesis);
        thesis.promote();

        return thesisRepository.save(thesis);
    }

    /**
     * Demotes the thesis to the previous state using the State Design Pattern.
     * 
     * @param id the thesis ID
     * @return the updated thesis
     * @throws IllegalArgumentException if thesis not found
     * @throws IllegalStateException if state transition is not allowed
     */
    public Thesis demoteState(Long id) {
        Thesis thesis = thesisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Thesis not found with id: " + id));

        ensureCanAccess(thesis);
        thesis.demote();

        return thesisRepository.save(thesis);
    }

    private void ensureCanAccess(Thesis thesis) {
        if (SecurityUtil.hasRole("ADMIN")) {
            return;
        }
        String email = SecurityUtil.currentEmail();
        String authorEmail = thesis.getAuthor() == null ? null : thesis.getAuthor().getEmail();
        if (email == null || authorEmail == null || !authorEmail.equalsIgnoreCase(email)) {
            throw new IllegalStateException("Access denied: you can only manage your own theses.");
        }
    }
}

