package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.JobRecommendation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface JobRecommendationRepository extends JpaRepository<JobRecommendation, Long> {

    JobRecommendation findTopByOrderByIdDesc();

    JobRecommendation findTopByOwnerEmailOrderByIdDesc(String ownerEmail);

}