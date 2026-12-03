package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.GithubReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GithubReviewRepository extends JpaRepository<GithubReview, Long> {

    GithubReview findTopByOwnerEmailOrderByIdDesc(String ownerEmail);

}