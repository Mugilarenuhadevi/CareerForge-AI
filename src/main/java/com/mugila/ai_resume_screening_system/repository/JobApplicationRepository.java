package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobApplicationRepository
        extends JpaRepository<JobApplication, Long> {

    List<JobApplication> findByUserId(Long userId);

    List<JobApplication> findAllByOrderByMatchScoreDesc();

    List<JobApplication> findByJobId(Long jobId);

    boolean existsByUserIdAndJobId(Long userId, Long jobId);
}
