package com.mugila.ai_resume_screening_system.dto;

public class GithubReviewRequest {

    private String githubUrl;

    public GithubReviewRequest() {
    }

    public GithubReviewRequest(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }
}