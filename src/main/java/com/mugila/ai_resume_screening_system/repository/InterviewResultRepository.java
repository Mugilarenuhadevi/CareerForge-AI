package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.InterviewResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InterviewResultRepository
        extends JpaRepository<InterviewResult,Long> {


    Optional<InterviewResult> findByUserId(Long userId);

}