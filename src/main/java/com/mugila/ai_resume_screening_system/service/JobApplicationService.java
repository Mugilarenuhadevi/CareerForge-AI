package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.Job;
import com.mugila.ai_resume_screening_system.model.JobApplication;
import com.mugila.ai_resume_screening_system.model.Resume;
import com.mugila.ai_resume_screening_system.repository.JobApplicationRepository;
import com.mugila.ai_resume_screening_system.repository.JobRepository;
import com.mugila.ai_resume_screening_system.repository.ResumeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
public class JobApplicationService {

    /** The ONLY statuses an application can have (matches the HR dashboard). */
    public static final String PENDING = "PENDING";
    public static final String SHORTLISTED = "SHORTLISTED";
    public static final String REJECTED = "REJECTED";

    private static final Set<String> ALLOWED_STATUSES =
            Set.of(PENDING, SHORTLISTED, REJECTED);

    private final JobApplicationRepository jobApplicationRepository;
    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;

    public JobApplicationService(
            JobApplicationRepository jobApplicationRepository,
            ResumeRepository resumeRepository,
            JobRepository jobRepository) {

        this.jobApplicationRepository = jobApplicationRepository;
        this.resumeRepository = resumeRepository;
        this.jobRepository = jobRepository;
    }


    // =====================================================
    // APPLY
    // The candidate is the logged-in user (taken from the JWT),
    // never a userId sent by the browser.
    // =====================================================

    public JobApplication apply(
            User candidate,
            Long resumeId,
            Long jobId) {

        if (resumeId == null || jobId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "resumeId and jobId are required");
        }

        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resume not found"));

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Job not found"));

        // The resume must belong to the person applying
        if (resume.getOwnerEmail() == null
                || !resume.getOwnerEmail().equalsIgnoreCase(
                candidate.getEmail())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only apply with your own resume. "
                            + "Please upload your resume again.");
        }

        if (jobApplicationRepository.existsByUserIdAndJobId(
                candidate.getId(), jobId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You have already applied for this job.");
        }

        JobApplication application = new JobApplication();
        application.setUserId(candidate.getId());
        application.setResumeId(resumeId);
        application.setJobId(jobId);
        application.setMatchScore(calculateMatchScore(resume, job));

        // HR decides; every application starts as PENDING
        application.setStatus(PENDING);

        return jobApplicationRepository.save(application);
    }


    // % of the job's required skills found in the resume
    private int calculateMatchScore(Resume resume, Job job) {

        List<String> jobSkills = splitSkills(job.getRequiredSkills());
        List<String> resumeSkills = splitSkills(resume.getSkills());

        if (jobSkills.isEmpty()) {
            return 0;
        }

        int matched = 0;

        for (String jobSkill : jobSkills) {
            if (resumeSkills.contains(jobSkill)) {
                matched++;
            }
        }

        return (matched * 100) / jobSkills.size();
    }

    private List<String> splitSkills(String skills) {

        if (skills == null || skills.isBlank()) {
            return List.of();
        }

        return Arrays.stream(skills.toLowerCase().split(","))
                .map(String::trim)
                .filter(skill -> !skill.isEmpty())
                .toList();
    }


    // =====================================================
    // HR QUERIES
    // =====================================================

    public List<JobApplication> getAllApplications() {
        return jobApplicationRepository.findAll();
    }

    public List<JobApplication> getApplicants(Long jobId) {
        return jobApplicationRepository.findByJobId(jobId);
    }


    // =====================================================
    // STATUS UPDATE  (single, validated implementation)
    // Used by /hr/dashboard/status/{id} AND /application/status/{id}
    // =====================================================

    public JobApplication updateStatus(
            Long applicationId,
            String status) {

        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Status is required");
        }

        String normalized = status.trim().toUpperCase();

        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid status. Allowed values: PENDING, SHORTLISTED, REJECTED");
        }

        JobApplication application =
                jobApplicationRepository.findById(applicationId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Application not found"));

        application.setStatus(normalized);

        return jobApplicationRepository.save(application);
    }
}
