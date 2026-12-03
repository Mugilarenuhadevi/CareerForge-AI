package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.CareerRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CareerRoadmapRepository extends JpaRepository<CareerRoadmap, Long> {

    CareerRoadmap findTopByOwnerEmailOrderByIdDesc(String ownerEmail);

}