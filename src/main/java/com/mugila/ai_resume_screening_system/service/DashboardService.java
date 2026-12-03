package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.dto.DashboardDTO;
import com.mugila.ai_resume_screening_system.model.GithubReview;
import com.mugila.ai_resume_screening_system.model.JobRecommendation;
import com.mugila.ai_resume_screening_system.model.PortfolioReview;
import com.mugila.ai_resume_screening_system.model.Resume;
import com.mugila.ai_resume_screening_system.repository.GithubReviewRepository;
import com.mugila.ai_resume_screening_system.repository.JobRecommendationRepository;
import com.mugila.ai_resume_screening_system.repository.PortfolioReviewRepository;
import com.mugila.ai_resume_screening_system.repository.ResumeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private PortfolioReviewRepository portfolioRepository;

    @Autowired
    private JobRecommendationRepository jobRepository;

    @Autowired
    private GithubReviewRepository githubRepository;

    /** Dashboard numbers of ONE user (the latest item of each kind). */
    public DashboardDTO getDashboard(String ownerEmail) {

        DashboardDTO dto = new DashboardDTO();

        Resume resume =
                resumeRepository.findTopByOwnerEmailOrderByIdDesc(ownerEmail);

        PortfolioReview portfolio =
                portfolioRepository.findTopByOwnerEmailOrderByIdDesc(ownerEmail);

        GithubReview github =
                githubRepository.findTopByOwnerEmailOrderByIdDesc(ownerEmail);

        JobRecommendation job =
                jobRepository.findTopByOwnerEmailOrderByIdDesc(ownerEmail);

        dto.setResumeScore(
                resume != null && resume.getScore() != null
                        ? resume.getScore() : 0);

        dto.setPortfolioScore(
                portfolio != null ? portfolio.getPortfolioScore() : 0);

        // Previously a hard-coded 85 for everybody; now the user's own score
        dto.setGithubScore(
                github != null && github.getGithubScore() != null
                        ? github.getGithubScore() : 0);

        dto.setRecommendedJob(
                job != null && job.getRecommendedJob() != null
                        && !job.getRecommendedJob().isBlank()
                        ? job.getRecommendedJob() : "Not Available");

        int overallScore = dto.getOverallScore();

        if (overallScore >= 85) {
            dto.setCareerLevel("Job Ready");
        } else if (overallScore >= 70) {
            dto.setCareerLevel("Almost Ready");
        } else if (overallScore >= 50) {
            dto.setCareerLevel("Intermediate");
        } else {
            dto.setCareerLevel("Needs Improvement");
        }

        return dto;
    }
}
