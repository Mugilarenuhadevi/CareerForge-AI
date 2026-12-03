package com.mugila.ai_resume_screening_system.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "hr_invitations")
public class HRInvitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Email address to which the invitation is sent
    @Column(nullable = false)
    private String email;

    // Unique invitation token
    @Column(nullable = false, unique = true, length = 100)
    private String token;

    // Invitation status
    // PENDING / USED / EXPIRED
    @Column(nullable = false)
    private String status;

    // Time when invitation was created
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Time until invitation is valid
    @Column(nullable = false)
    private LocalDateTime expiresAt;

    // Optional details entered by the admin when inviting
    private String name;

    private String company;


    // =====================================================
    // CONSTRUCTORS
    // =====================================================

    public HRInvitation() {
    }


    public HRInvitation(
            String email,
            String token,
            String status,
            LocalDateTime createdAt,
            LocalDateTime expiresAt) {

        this.email = email;
        this.token = token;
        this.status = status;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }


    // =====================================================
    // GETTERS AND SETTERS
    // =====================================================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }


    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}