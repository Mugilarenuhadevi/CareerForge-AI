package com.mugila.ai_resume_screening_system.model;

import jakarta.persistence.*;

@Entity
@Table(name = "portfolio_reviews")
public class PortfolioReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String portfolioUrl;

    // Email of the user who created this record
    private String ownerEmail;

    @Column(length = 5000)
    private String portfolioSummary;

    @Column(length = 5000)
    private String uiReview;

    @Column(length = 5000)
    private String projectReview;

    @Column(length = 5000)
    private String missingSkills;

    @Column(length = 5000)
    private String suggestions;

    private int portfolioScore;

    public PortfolioReview() {
    }

    public Long getId() {
        return id;
    }

    public String getPortfolioUrl() {
        return portfolioUrl;
    }

    public void setPortfolioUrl(String portfolioUrl) {
        this.portfolioUrl = portfolioUrl;
    }

    public String getPortfolioSummary() {
        return portfolioSummary;
    }

    public void setPortfolioSummary(String portfolioSummary) {
        this.portfolioSummary = portfolioSummary;
    }

    public String getUiReview() {
        return uiReview;
    }

    public void setUiReview(String uiReview) {
        this.uiReview = uiReview;
    }

    public String getProjectReview() {
        return projectReview;
    }

    public void setProjectReview(String projectReview) {
        this.projectReview = projectReview;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String suggestions) {
        this.suggestions = suggestions;
    }

    public int getPortfolioScore() {
        return portfolioScore;
    }

    public void setPortfolioScore(int portfolioScore) {
        this.portfolioScore = portfolioScore;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }
}
