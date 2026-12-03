package com.mugila.ai_resume_screening_system.dto;

public class HRInvitationRequest {

    private String name;
    private String email;
    private String company;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public HRInvitationRequest() {
    }


    // =====================================================
    // GETTERS
    // =====================================================

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getCompany() {
        return company;
    }


    // =====================================================
    // SETTERS
    // =====================================================

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCompany(String company) {
        this.company = company;
    }
}