package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.dto.CandidateDetailsDTO;
import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.Job;
import com.mugila.ai_resume_screening_system.model.JobApplication;
import com.mugila.ai_resume_screening_system.model.Resume;
import com.mugila.ai_resume_screening_system.repository.JobApplicationRepository;
import com.mugila.ai_resume_screening_system.repository.JobRepository;
import com.mugila.ai_resume_screening_system.repository.ResumeRepository;
import com.mugila.ai_resume_screening_system.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@Service
public class CandidateDetailsService {

    private final JobApplicationRepository jobApplicationRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final JobRepository jobRepository;
    private final SkillGapService skillGapService;
    private final ResumeService resumeService;

    public CandidateDetailsService(
            JobApplicationRepository jobApplicationRepository,
            UserRepository userRepository,
            ResumeRepository resumeRepository,
            JobRepository jobRepository,
            SkillGapService skillGapService,
            ResumeService resumeService) {

        this.jobApplicationRepository = jobApplicationRepository;
        this.userRepository = userRepository;
        this.resumeRepository = resumeRepository;
        this.jobRepository = jobRepository;
        this.skillGapService = skillGapService;
        this.resumeService = resumeService;
    }

    // =====================================================
    // GET COMPLETE CANDIDATE DETAILS
    // =====================================================

    public CandidateDetailsDTO getCandidateDetails(Long applicationId) {

        // =====================================================
        // GET APPLICATION
        // =====================================================

        JobApplication application =
                jobApplicationRepository
                        .findById(applicationId)
                        .orElseThrow(() ->
                                new ResponseStatusException(
                                        HttpStatus.NOT_FOUND,
                                        "Application not found"
                                ));

        // =====================================================
        // GET USER
        // =====================================================

        User user =
                userRepository
                        .findById(application.getUserId())
                        .orElse(null);

        // =====================================================
        // GET RESUME
        // =====================================================

        Resume resume =
                resumeRepository
                        .findById(application.getResumeId())
                        .orElse(null);

        // =====================================================
        // GET JOB
        // =====================================================

        Job job =
                jobRepository
                        .findById(application.getJobId())
                        .orElse(null);

        // =====================================================
        // CREATE DTO
        // =====================================================

        CandidateDetailsDTO dto =
                new CandidateDetailsDTO();

        // =====================================================
        // APPLICATION DETAILS
        // =====================================================

        dto.setApplicationId(
                application.getId()
        );

        dto.setStatus(
                application.getStatus()
        );

        dto.setMatchScore(
                application.getMatchScore()
        );

        // =====================================================
        // USER DETAILS
        // =====================================================

        dto.setUserId(
                application.getUserId()
        );

        if (user != null) {

            dto.setName(
                    user.getName()
            );

            dto.setEmail(
                    user.getEmail()
            );
        }

        // =====================================================
        // RESUME DETAILS
        // =====================================================

        dto.setResumeId(
                application.getResumeId()
        );

        if (resume != null) {

            dto.setResumeFileName(
                    resume.getResumeFileName()
            );

            dto.setSkills(
                    resume.getSkills()
            );

            dto.setResumeScore(
                    resume.getScore()
            );

            // =================================================
            // CALCULATE MISSING SKILLS
            // =================================================

            List<String> resumeSkills =
                    Arrays.stream(
                                    resume.getSkills() == null
                                            ? new String[0]
                                            : resume.getSkills().split(",")
                            )
                            .map(String::trim)
                            .filter(skill -> !skill.isEmpty())
                            .toList();

            List<String> missingSkills =
                    skillGapService.findMissingSkills(
                            resumeSkills
                    );

            // IMPORTANT:
            // CandidateDetailsDTO expects String
            // NOT List<String>

            dto.setMissingSkills(
                    String.join(
                            ", ",
                            missingSkills
                    )
            );

            // =================================================
            // GENERATE SUGGESTIONS
            // =================================================

            String suggestions =
                    resumeService.generateSuggestions(
                            missingSkills
                    );

            dto.setSuggestions(
                    suggestions
            );
        }

        // =====================================================
        // JOB DETAILS
        // =====================================================

        dto.setJobId(
                application.getJobId()
        );

        if (job != null) {

            dto.setJobTitle(
                    job.getJobTitle()
            );

            dto.setCompany(
                    job.getCompany()
            );

            dto.setRequiredSkills(
                    job.getRequiredSkills()
            );

            dto.setMinimumScore(
                    job.getMinimumScore()
            );
        }

        return dto;
    }
}