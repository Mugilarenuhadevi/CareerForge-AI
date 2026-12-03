package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.Roadmap;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadmapRepository
        extends JpaRepository<Roadmap, Long> {

    Roadmap findByRole(String role);

}