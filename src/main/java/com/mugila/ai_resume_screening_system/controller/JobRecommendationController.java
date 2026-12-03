package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.model.JobRecommendation;
import com.mugila.ai_resume_screening_system.repository.JobRecommendationRepository;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.JobRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/job")
@CrossOrigin(origins = "*")
public class JobRecommendationController {

    @Autowired
    private JobRecommendationService jobRecommendationService;

    @Autowired
    private JobRecommendationRepository jobRecommendationRepository;

    @Autowired
    private CurrentUser currentUser;

    @PostMapping("/recommend")
    public JobRecommendation recommendJob(
            @RequestBody Map<String, String> request,
            Authentication authentication) {

        String skills = request.get("skills");

        if (skills == null || skills.trim().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Skills are required");
        }

        return jobRecommendationService.recommendJob(
                skills.trim(), currentUser.email(authentication));
    }

    // Latest AI recommendation of the logged-in user.
    // ("/job/latest" is the latest JOB POSTING - a different thing.)
    @GetMapping("/recommendation/latest")
    public ResponseEntity<JobRecommendation> latestRecommendation(
            Authentication authentication) {

        JobRecommendation recommendation =
                jobRecommendationRepository.findTopByOwnerEmailOrderByIdDesc(
                        currentUser.email(authentication));

        if (recommendation == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(recommendation);
    }
}
