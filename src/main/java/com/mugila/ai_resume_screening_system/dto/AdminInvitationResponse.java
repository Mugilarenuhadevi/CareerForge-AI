package com.mugila.ai_resume_screening_system.dto;

import java.time.LocalDateTime;

public class AdminInvitationResponse {

    private String message;
    private String email;
    private String token;
    private String status;
    private LocalDateTime expiresAt;

    public AdminInvitationResponse() {
    }

    public AdminInvitationResponse(
            String message,
            String email) {
        this.message = message;
        this.email = email;
    }

    public AdminInvitationResponse(
            String message,
            String email,
            String token,
            String status,
            LocalDateTime expiresAt) {
        this.message = message;
        this.email = email;
        this.token = token;
        this.status = status;
        this.expiresAt = expiresAt;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
