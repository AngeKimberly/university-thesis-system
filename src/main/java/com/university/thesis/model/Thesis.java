package com.university.thesis.model;

import com.university.thesis.pattern.DraftState;
import com.university.thesis.pattern.PendingState;
import com.university.thesis.pattern.PublishedState;
import com.university.thesis.pattern.ThesisState;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.LocalDateTime; // <--- 1. Import LocalDateTime

@Entity
@Table(name = "theses")
@Data
public class Thesis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String abstractText;

    @Column(nullable = false)
    private String status = "DRAFT";

    // --- 2. ADD THIS MISSING FIELD ---
    private LocalDateTime submissionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User author;

    @Transient
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ThesisState state;

    public Thesis() {
        syncStateFromStatus();
    }

    public Thesis(String title, String abstractText, User author) {
        this.title = title;
        this.abstractText = abstractText;
        this.author = author;
        this.status = "DRAFT";
        this.submissionDate = LocalDateTime.now(); // <--- 3. INITIALIZE IT HERE
        syncStateFromStatus();
    }

    @PostLoad
    @PostPersist
    @PostUpdate
    void syncStateFromStatus() {
        String normalized = (status == null ? "DRAFT" : status.trim().toUpperCase());
        this.status = normalized;
        this.state = switch (normalized) {
            case "DRAFT" -> new DraftState();
            case "PENDING" -> new PendingState();
            case "PUBLISHED" -> new PublishedState();
            default -> throw new IllegalArgumentException("Invalid thesis status: " + status);
        };
    }

    public void setStatus(String status) {
        this.status = status;
        syncStateFromStatus();
    }

    public void promote() {
        syncStateFromStatus();
        state.next(this);
        syncStateFromStatus();
    }

    public void demote() {
        syncStateFromStatus();
        state.prev(this);
        syncStateFromStatus();
    }
}