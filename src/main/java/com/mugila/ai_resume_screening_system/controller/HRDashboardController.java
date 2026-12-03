package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.dto.CandidateDetailsDTO;
import com.mugila.ai_resume_screening_system.model.JobApplication;
import com.mugila.ai_resume_screening_system.repository.JobApplicationRepository;
import com.mugila.ai_resume_screening_system.service.CandidateDetailsService;
import com.mugila.ai_resume_screening_system.service.JobApplicationService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/hr/dashboard")
@CrossOrigin(origins = "*")
public class HRDashboardController {

    private final JobApplicationRepository jobApplicationRepository;

    private final CandidateDetailsService candidateDetailsService;

    private final JobApplicationService jobApplicationService;


    public HRDashboardController(
            JobApplicationRepository jobApplicationRepository,
            CandidateDetailsService candidateDetailsService,
            JobApplicationService jobApplicationService) {

        this.jobApplicationRepository =
                jobApplicationRepository;

        this.candidateDetailsService =
                candidateDetailsService;

        this.jobApplicationService =
                jobApplicationService;
    }


    // =========================================================
    // GET ALL APPLICATIONS
    // =========================================================

    @GetMapping("/applications")
    public List<JobApplication> getAllApplications() {

        return jobApplicationRepository.findAll();
    }


    // =========================================================
    // GET TOP CANDIDATES
    // =========================================================

    @GetMapping("/top-candidates")
    public List<JobApplication> getTopCandidates() {

        return jobApplicationRepository
                .findAllByOrderByMatchScoreDesc();
    }


    // =========================================================
    // GET APPLICATIONS FOR JOB
    // =========================================================

    @GetMapping("/job/{jobId}")
    public List<JobApplication> getApplicationsByJob(
            @PathVariable Long jobId) {

        return jobApplicationRepository
                .findByJobId(jobId);
    }


    // =========================================================
    // GET APPLICATIONS FOR USER
    // =========================================================

    @GetMapping("/user/{userId}")
    public List<JobApplication> getApplicationsByUser(
            @PathVariable Long userId) {

        return jobApplicationRepository
                .findByUserId(userId);
    }


    // =========================================================
    // GET COMPLETE CANDIDATE DETAILS
    // =========================================================

    @GetMapping("/candidate/{applicationId}")
    public CandidateDetailsDTO getCandidateDetails(
            @PathVariable Long applicationId) {

        return candidateDetailsService
                .getCandidateDetails(applicationId);
    }


    // =========================================================
    // UPDATE STATUS
    // =========================================================

    @PutMapping("/status/{id}")
    public JobApplication updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        // One validated implementation (PENDING / SHORTLISTED / REJECTED)
        return jobApplicationService.updateStatus(id, status);
    }


    @DeleteMapping("/application/{id}")
    public String deleteApplication(
            @PathVariable Long id) {


        if (!jobApplicationRepository
                .existsById(id)) {

            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Application not found"
            );
        }


        jobApplicationRepository
                .deleteById(id);


        return "Application deleted successfully";
    }
}