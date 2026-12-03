package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.dto.AdminHRResponse;
import com.mugila.ai_resume_screening_system.dto.AdminInvitationRequest;
import com.mugila.ai_resume_screening_system.dto.AdminInvitationResponse;
import com.mugila.ai_resume_screening_system.dto.AdminStatsResponse;
import com.mugila.ai_resume_screening_system.dto.AdminUserResponse;
import com.mugila.ai_resume_screening_system.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Everything under /admin/** is restricted to role ADMIN in SecurityConfig.
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<AdminUserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/hr")
    public ResponseEntity<List<AdminHRResponse>> getAllHR() {
        return ResponseEntity.ok(adminService.getAllHR());
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getStats() {
        return ResponseEntity.ok(adminService.getStats());
    }

    @PostMapping("/hr/invite")
    public ResponseEntity<AdminInvitationResponse> inviteHR(
            @RequestBody AdminInvitationRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(adminService.inviteHR(request));
    }
}
