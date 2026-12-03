package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.PortfolioReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PortfolioReviewRepository extends JpaRepository<PortfolioReview, Long> {

    PortfolioReview findTopByOrderByIdDesc();

    PortfolioReview findTopByOwnerEmailOrderByIdDesc(String ownerEmail);

}