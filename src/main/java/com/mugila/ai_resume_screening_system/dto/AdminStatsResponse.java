package com.mugila.ai_resume_screening_system.dto;

public class AdminStatsResponse {

    private long totalUsers;          // accounts with role USER (candidates)
    private long totalHR;             // accounts with role HR
    private long totalAdmins;         // accounts with role ADMIN
    private long pendingInvitations;  // PENDING and not yet expired

    public AdminStatsResponse() {
    }

    public AdminStatsResponse(
            long totalUsers,
            long totalHR,
            long totalAdmins,
            long pendingInvitations) {
        this.totalUsers = totalUsers;
        this.totalHR = totalHR;
        this.totalAdmins = totalAdmins;
        this.pendingInvitations = pendingInvitations;
    }

    public long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }

    public long getTotalHR() { return totalHR; }
    public void setTotalHR(long totalHR) { this.totalHR = totalHR; }

    public long getTotalAdmins() { return totalAdmins; }
    public void setTotalAdmins(long totalAdmins) { this.totalAdmins = totalAdmins; }

    public long getPendingInvitations() { return pendingInvitations; }
    public void setPendingInvitations(long pendingInvitations) { this.pendingInvitations = pendingInvitations; }
}
