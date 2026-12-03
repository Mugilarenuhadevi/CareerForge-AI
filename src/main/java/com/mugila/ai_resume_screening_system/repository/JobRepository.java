package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.Job;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCompany(String company);

}