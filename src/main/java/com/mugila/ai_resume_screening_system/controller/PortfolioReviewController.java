package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.model.PortfolioReview;
import com.mugila.ai_resume_screening_system.repository.PortfolioReviewRepository;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.PortfolioReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/portfolio")
@CrossOrigin(origins = "*")
public class PortfolioReviewController {

    @Autowired
    private PortfolioReviewService portfolioReviewService;

    @Autowired
    private PortfolioReviewRepository portfolioReviewRepository;

    @Autowired
    private CurrentUser currentUser;

    @PostMapping("/review")
    public PortfolioReview reviewPortfolio(
            @RequestParam String portfolioUrl,
            Authentication authentication) {

        return portfolioReviewService.reviewPortfolio(
                portfolioUrl,
                currentUser.email(authentication));
    }

    // Latest review of the logged-in user (used by dashboard + portfolio page)
    @GetMapping("/latest")
    public ResponseEntity<PortfolioReview> latest(
            Authentication authentication) {

        PortfolioReview review =
                portfolioReviewRepository.findTopByOwnerEmailOrderByIdDesc(
                        currentUser.email(authentication));

        if (review == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(review);
    }
}
