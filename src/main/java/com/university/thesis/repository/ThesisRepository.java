package com.university.thesis.repository;

import com.university.thesis.model.Thesis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Thesis entity.
 * Provides CRUD operations and custom query methods.
 */
@Repository
public interface ThesisRepository extends JpaRepository<Thesis, Long> {

    // --- FIX FOR DASHBOARD ---
    // This was missing! It allows you to count "PENDING" or "PUBLISHED" theses.
    long countByStatus(String status);

    // --- EXISTING METHODS ---
    Page<Thesis> findByAuthorEmail(String email, Pageable pageable);
    
    @Query("SELECT t FROM Thesis t WHERE " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(t.author.email) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<Thesis> searchByTitleOrAuthor(@Param("query") String query, Pageable pageable);
    
    @Query("SELECT t FROM Thesis t WHERE " +
           "t.author.email = :email AND (" +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(t.author.email) LIKE LOWER(CONCAT('%', :query, '%')))")
    Page<Thesis> searchByTitleOrAuthorForUser(@Param("email") String email, @Param("query") String query, Pageable pageable);
}