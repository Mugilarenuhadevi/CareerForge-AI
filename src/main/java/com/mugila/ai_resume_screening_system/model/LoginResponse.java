package com.mugila.ai_resume_screening_system.model;

public class LoginResponse {

    private Long id;

    private String message;
    private String name;
    private String email;
    private String role;
    private String token;


    // ==========================================
    // MESSAGE
    // ==========================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }


    // ==========================================
    // NAME
    // ==========================================

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    // ==========================================
    // EMAIL
    // ==========================================

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }


    // ==========================================
    // ROLE
    // ==========================================

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }


    // ==========================================
    // TOKEN
    // ==========================================

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
}