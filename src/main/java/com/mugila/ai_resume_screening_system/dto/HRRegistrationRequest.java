package com.mugila.ai_resume_screening_system.dto;

public class HRRegistrationRequest {

    private String name;

    private String email;

    private String password;

    private String invitationToken;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public HRRegistrationRequest() {
    }


    // =====================================================
    // NAME
    // =====================================================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    // =====================================================
    // EMAIL
    // =====================================================

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    // =====================================================
    // PASSWORD
    // =====================================================

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }


    // =====================================================
    // INVITATION TOKEN
    // =====================================================

    public String getInvitationToken() {
        return invitationToken;
    }

    public void setInvitationToken(
            String invitationToken) {

        this.invitationToken =
                invitationToken;
    }
}