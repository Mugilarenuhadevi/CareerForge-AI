package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.model.GithubReview;
import com.mugila.ai_resume_screening_system.repository.GithubReviewRepository;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.GithubReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/github")
@CrossOrigin(origins = "*")
public class GithubReviewController {

    @Autowired
    private GithubReviewService githubReviewService;

    @Autowired
    private GithubReviewRepository githubReviewRepository;

    @Autowired
    private CurrentUser currentUser;

    @PostMapping("/review")
    public GithubReview reviewGithubRepository(
            @RequestParam String githubUrl,
            Authentication authentication) {

        return githubReviewService.reviewProject(
                githubUrl,
                currentUser.email(authentication));
    }

    // Latest review of the logged-in user (used by the dashboard)
    @GetMapping("/latest")
    public ResponseEntity<GithubReview> latest(
            Authentication authentication) {

        GithubReview review =
                githubReviewRepository.findTopByOwnerEmailOrderByIdDesc(
                        currentUser.email(authentication));

        if (review == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(review);
    }
}
