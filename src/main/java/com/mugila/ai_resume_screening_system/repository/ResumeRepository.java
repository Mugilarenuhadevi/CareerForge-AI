package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Resume findTopByOrderByIdDesc();

    List<Resume> findAllByOrderByScoreDesc();

    // Per-user lookups
    Resume findTopByOwnerEmailOrderByIdDesc(String ownerEmail);

    List<Resume> findByOwnerEmail(String ownerEmail);
}
