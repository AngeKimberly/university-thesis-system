package com.university.thesis.repository;

import com.university.thesis.model.Review;
import com.university.thesis.model.Thesis; // <--- Import Thesis
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List; // <--- Import List

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    
    // This is the method your Controller is looking for!
    List<Review> findByThesis(Thesis thesis);
}