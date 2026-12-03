package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.JobApplication;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.JobApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * Role rules live in SecurityConfig:
 *   POST /application/apply        -> USER
 *   GET  /application/all          -> HR
 *   GET  /application/applicants/* -> HR
 *   PUT  /application/status/*     -> HR
 * The old "role" request header (which anybody could fake) is gone.
 */
@RestController
@RequestMapping("/application")
public class JobApplicationController {

    private final JobApplicationService jobApplicationService;
    private final CurrentUser currentUser;

    public JobApplicationController(
            JobApplicationService jobApplicationService,
            CurrentUser currentUser) {

        this.jobApplicationService = jobApplicationService;
        this.currentUser = currentUser;
    }

    /** Body: { "resumeId": 1, "jobId": 2 }  (userId comes from the JWT) */
    @PostMapping("/apply")
    public ResponseEntity<JobApplication> apply(
            @RequestBody JobApplication request,
            Authentication authentication) {

        User candidate = currentUser.user(authentication);

        JobApplication saved = jobApplicationService.apply(
                candidate,
                request.getResumeId(),
                request.getJobId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/all")
    public List<JobApplication> getAllApplications() {
        return jobApplicationService.getAllApplications();
    }

    @GetMapping("/applicants/{jobId}")
    public List<JobApplication> getApplicants(
            @PathVariable Long jobId) {

        return jobApplicationService.getApplicants(jobId);
    }

    @PutMapping("/status/{applicationId}")
    public JobApplication updateStatus(
            @PathVariable Long applicationId,
            @RequestParam String status) {

        return jobApplicationService.updateStatus(applicationId, status);
    }
}
