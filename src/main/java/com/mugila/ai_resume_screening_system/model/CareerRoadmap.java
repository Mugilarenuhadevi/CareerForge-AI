package com.mugila.ai_resume_screening_system.model;

import jakarta.persistence.*;

@Entity
@Table(name = "career_roadmaps")
public class CareerRoadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 1000)
    private String skills;

    // Email of the user who created this record
    private String ownerEmail;

    @Column(columnDefinition = "TEXT")
    private String day30Plan;

    @Column(columnDefinition = "TEXT")
    private String day60Plan;

    @Column(columnDefinition = "TEXT")
    private String day90Plan;

    @Column(columnDefinition = "TEXT")
    private String recommendedProjects;

    @Column(columnDefinition = "TEXT")
    private String recommendedCourses;

    @Column(columnDefinition = "TEXT")
    private String certifications;

    public CareerRoadmap() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getDay30Plan() {
        return day30Plan;
    }

    public void setDay30Plan(String day30Plan) {
        this.day30Plan = day30Plan;
    }

    public String getDay60Plan() {
        return day60Plan;
    }

    public void setDay60Plan(String day60Plan) {
        this.day60Plan = day60Plan;
    }

    public String getDay90Plan() {
        return day90Plan;
    }

    public void setDay90Plan(String day90Plan) {
        this.day90Plan = day90Plan;
    }

    public String getRecommendedProjects() {
        return recommendedProjects;
    }

    public void setRecommendedProjects(String recommendedProjects) {
        this.recommendedProjects = recommendedProjects;
    }

    public String getRecommendedCourses() {
        return recommendedCourses;
    }

    public void setRecommendedCourses(String recommendedCourses) {
        this.recommendedCourses = recommendedCourses;
    }

    public String getCertifications() {
        return certifications;
    }

    public void setCertifications(String certifications) {
        this.certifications = certifications;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }
}
