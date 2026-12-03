package com.mugila.ai_resume_screening_system.dto;

public class CandidateDetailsDTO {

    // =====================================================
    // APPLICATION DETAILS
    // =====================================================

    private Long applicationId;
    private String status;
    private Integer matchScore;


    // =====================================================
    // USER DETAILS
    // =====================================================

    private Long userId;
    private String name;
    private String email;


    // =====================================================
    // RESUME DETAILS
    // =====================================================

    private Long resumeId;
    private String resumeFileName;
    private String skills;
    private Integer resumeScore;

    private String missingSkills;

    private String suggestions;


    // =====================================================
    // JOB DETAILS
    // =====================================================

    private Long jobId;
    private String jobTitle;
    private String company;
    private String requiredSkills;
    private Integer minimumScore;


    // =====================================================
    // APPLICATION
    // =====================================================

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public Integer getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(Integer matchScore) {
        this.matchScore = matchScore;
    }


    // =====================================================
    // USER
    // =====================================================

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    // =====================================================
    // RESUME
    // =====================================================

    public Long getResumeId() {
        return resumeId;
    }

    public void setResumeId(Long resumeId) {
        this.resumeId = resumeId;
    }


    public String getResumeFileName() {
        return resumeFileName;
    }

    public void setResumeFileName(String resumeFileName) {
        this.resumeFileName = resumeFileName;
    }


    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }


    public Integer getResumeScore() {
        return resumeScore;
    }

    public void setResumeScore(Integer resumeScore) {
        this.resumeScore = resumeScore;
    }


    // =====================================================
    // MISSING SKILLS
    // =====================================================

    public String getMissingSkills() {
        return missingSkills;
    }

    public void setMissingSkills(String missingSkills) {
        this.missingSkills = missingSkills;
    }


    // =====================================================
    // SUGGESTIONS
    // =====================================================

    public String getSuggestions() {
        return suggestions;
    }

    public void setSuggestions(String suggestions) {
        this.suggestions = suggestions;
    }


    // =====================================================
    // JOB
    // =====================================================

    public Long getJobId() {
        return jobId;
    }

    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }


    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }


    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }


    public String getRequiredSkills() {
        return requiredSkills;
    }

    public void setRequiredSkills(String requiredSkills) {
        this.requiredSkills = requiredSkills;
    }


    public Integer getMinimumScore() {
        return minimumScore;
    }

    public void setMinimumScore(Integer minimumScore) {
        this.minimumScore = minimumScore;
    }
}