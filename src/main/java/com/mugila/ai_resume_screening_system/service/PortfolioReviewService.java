package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.model.PortfolioReview;
import com.mugila.ai_resume_screening_system.repository.PortfolioReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PortfolioReviewService {

    @Autowired
    private PortfolioReviewRepository repository;

    @Autowired
    private OllamaService ollamaService;

    public PortfolioReview reviewPortfolio(String portfolioUrl, String ownerEmail) {

        if (portfolioUrl == null || portfolioUrl.isBlank()) {
            throw new IllegalArgumentException("Portfolio URL is required");
        }

        portfolioUrl = portfolioUrl.trim();

        if (!portfolioUrl.startsWith("http://")
                && !portfolioUrl.startsWith("https://")) {
            throw new IllegalArgumentException(
                    "Portfolio URL must start with http:// or https://");
        }

        PortfolioReview review = new PortfolioReview();

        review.setPortfolioUrl(portfolioUrl);
        review.setOwnerEmail(ownerEmail);

        String prompt = """
You are a Senior Software Engineer and UI/UX Expert.

Analyze this Portfolio Website.

Portfolio URL:
%s

Return ONLY in the following format.

SUMMARY:
<summary>

UI_REVIEW:
<ui review>

PROJECT_REVIEW:
<project review>

MISSING_SKILLS:
<missing skills>

SUGGESTIONS:
<suggestions>

SCORE:
<number between 0 and 100>

Do not return anything except this format.
""".formatted(portfolioUrl);

        String aiResponse = ollamaService.askAI(prompt);

        System.out.println("===== AI RESPONSE =====");
        System.out.println(aiResponse);

        review.setPortfolioSummary(
                extract(aiResponse, "SUMMARY:", "UI_REVIEW:")
        );

        review.setUiReview(
                extract(aiResponse, "UI_REVIEW:", "PROJECT_REVIEW:")
        );

        review.setProjectReview(
                extract(aiResponse, "PROJECT_REVIEW:", "MISSING_SKILLS:")
        );

        review.setMissingSkills(
                extract(aiResponse, "MISSING_SKILLS:", "SUGGESTIONS:")
        );

        review.setSuggestions(
                extract(aiResponse, "SUGGESTIONS:", "SCORE:")
        );

        String score =
                extract(aiResponse, "SCORE:", null);

        try {
            review.setPortfolioScore(
                    Integer.parseInt(score.trim())
            );
        }
        catch (Exception e) {
            review.setPortfolioScore(80);
        }

        return repository.save(review);
    }

    private String extract(String text,
                           String start,
                           String end) {

        int startIndex = text.indexOf(start);

        if (startIndex == -1)
            return "";

        startIndex += start.length();

        if (end == null) {
            return text.substring(startIndex).trim();
        }

        int endIndex = text.indexOf(end, startIndex);

        if (endIndex == -1) {
            return text.substring(startIndex).trim();
        }

        return text.substring(startIndex, endIndex).trim();
    }

}