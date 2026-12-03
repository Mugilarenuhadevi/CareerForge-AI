package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.ApplicationResponse;
import com.mugila.ai_resume_screening_system.model.Job;
import com.mugila.ai_resume_screening_system.model.JobApplication;
import com.mugila.ai_resume_screening_system.repository.JobApplicationRepository;
import com.mugila.ai_resume_screening_system.repository.JobRepository;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/user/dashboard")
public class UserDashboardController {

    private final JobApplicationRepository jobApplicationRepository;
    private final JobRepository jobRepository;
    private final CurrentUser currentUser;

    public UserDashboardController(
            JobApplicationRepository jobApplicationRepository,
            JobRepository jobRepository,
            CurrentUser currentUser) {

        this.jobApplicationRepository = jobApplicationRepository;
        this.jobRepository = jobRepository;
        this.currentUser = currentUser;
    }

    // My applications (what the candidate dashboard uses)
    @GetMapping("/me")
    public List<ApplicationResponse> getMyApplications(
            Authentication authentication) {

        User user = currentUser.user(authentication);

        return build(user.getId());
    }

    // Kept for compatibility: only your own id (or HR / ADMIN)
    @GetMapping("/{userId}")
    public List<ApplicationResponse> getUserDashboard(
            @PathVariable Long userId,
            Authentication authentication) {

        User user = currentUser.user(authentication);

        boolean self = user.getId() != null
                && user.getId().equals(userId);

        if (!self && !currentUser.isHrOrAdmin(authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view your own applications.");
        }

        return build(userId);
    }

    private List<ApplicationResponse> build(Long userId) {

        List<JobApplication> applications =
                jobApplicationRepository.findByUserId(userId);

        return applications.stream().map(application -> {

            Job job = jobRepository
                    .findById(application.getJobId())
                    .orElse(null);

            ApplicationResponse response = new ApplicationResponse();

            response.setJobTitle(
                    job == null ? "(job removed)" : job.getJobTitle());

            response.setCompany(
                    job == null ? "-" : job.getCompany());

            response.setMatchScore(application.getMatchScore());
            response.setStatus(application.getStatus());

            return response;

        }).toList();
    }
}
