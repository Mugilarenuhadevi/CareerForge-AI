package com.mugila.ai_resume_screening_system.dto;

public class DashboardDTO {

    private int resumeScore;
    private int portfolioScore;
    private int githubScore;
    private String recommendedJob;
    private String careerLevel;

    public DashboardDTO() {
    }

    public int getResumeScore() {
        return resumeScore;
    }

    public void setResumeScore(int resumeScore) {
        this.resumeScore = resumeScore;
    }

    public int getPortfolioScore() {
        return portfolioScore;
    }

    public void setPortfolioScore(int portfolioScore) {
        this.portfolioScore = portfolioScore;
    }

    public int getGithubScore() {
        return githubScore;
    }

    public void setGithubScore(int githubScore) {
        this.githubScore = githubScore;
    }

    public String getRecommendedJob() {
        return recommendedJob;
    }

    public void setRecommendedJob(String recommendedJob) {
        this.recommendedJob = recommendedJob;
    }

    public String getCareerLevel() {
        return careerLevel;
    }

    public void setCareerLevel(String careerLevel) {
        this.careerLevel = careerLevel;
    }

    public int getOverallScore() {
        return (resumeScore + portfolioScore + githubScore) / 3;
    }
}