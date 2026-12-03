package com.mugila.ai_resume_screening_system.model;

import jakarta.persistence.*;

@Entity
@Table(name = "job_recommendations")
public class JobRecommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String skills;

    // Email of the user who created this record
    private String ownerEmail;

    @Column(columnDefinition = "TEXT")
    private String recommendedJob;

    @Column(columnDefinition = "TEXT")
    private String companies;

    @Column(columnDefinition = "TEXT")
    private String salaryRange;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(columnDefinition = "TEXT")
    private String missingSkills;

    @Column(columnDefinition = "TEXT")
    private String learningPath;

    public JobRecommendation() {
    }

    public Long getId() {
        return id;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getRecommendedJob() {
        return recommendedJob;
    }

    public void setRecommendedJob(String recommendedJob) {
        this.recommendedJob = recommendedJob;
    }

    public String getCompanies() {
        return companies;
    }

    public void setCompanies(String companies) {
        this.companies = companies;
    }

    public String getSalaryRange() {
        return salaryRange;
    }

    public void setSalaryRange(String salaryRange) {
        this.salaryRange = salaryRange;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }

    public String getLearningPath() {
        return learningPath;
    }

    public void setLearningPath(String learningPath) {
        this.learningPath = learningPath;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }
}
