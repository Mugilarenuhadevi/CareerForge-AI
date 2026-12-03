package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.model.Job;
import com.mugila.ai_resume_screening_system.repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {

        this.jobRepository = jobRepository;
    }

    // ==============================
    // Save Job
    // ==============================

    public Job saveJob(Job job) {

        return jobRepository.save(job);
    }

    // ==============================
    // Get All Jobs
    // ==============================

    public List<Job> getAllJobs() {

        return jobRepository.findAll();
    }
}