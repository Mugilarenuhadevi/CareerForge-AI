package com.mugila.ai_resume_screening_system.dto;

import java.time.LocalDateTime;

/**
 * One row of the "HR Management" table.
 *   status ACTIVE  -> a real HR account
 *   status PENDING -> invited, has not registered yet (token is included
 *                     so the admin can hand it over)
 *   status EXPIRED -> invitation older than 24 hours
 */
public class AdminHRResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private String company;
    private String status;
    private String invitationToken;
    private LocalDateTime expiresAt;

    public AdminHRResponse() {
    }

    public AdminHRResponse(
            Long id,
            String name,
            String email,
            String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
    }

    public AdminHRResponse(
            Long id,
            String name,
            String email,
            String role,
            String company,
            String status,
            String invitationToken,
            LocalDateTime expiresAt) {
        this(id, name, email, role);
        this.company = company;
        this.status = status;
        this.invitationToken = invitationToken;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getInvitationToken() { return invitationToken; }
    public void setInvitationToken(String invitationToken) { this.invitationToken = invitationToken; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
