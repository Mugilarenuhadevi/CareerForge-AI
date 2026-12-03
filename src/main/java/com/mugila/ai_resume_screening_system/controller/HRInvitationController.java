package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.dto.HRInvitationRequest;
import com.mugila.ai_resume_screening_system.model.HRInvitation;
import com.mugila.ai_resume_screening_system.service.HRInvitationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;

/*
 * Existing invitation endpoints (kept).
 *
 *   POST /hr/invitation/create   -> ADMIN only (see SecurityConfig)
 *   GET  /hr/invitation/verify   -> public (used before HR registers)
 *
 * The admin dashboard uses POST /admin/hr/invite, which calls the same
 * HRInvitationService.
 */
@RestController
@RequestMapping("/hr/invitation")
@CrossOrigin(origins = "*")
public class HRInvitationController {

    private final HRInvitationService hrInvitationService;

    public HRInvitationController(
            HRInvitationService hrInvitationService) {

        this.hrInvitationService = hrInvitationService;
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createInvitation(
            @RequestBody HRInvitationRequest request) {

        HRInvitation invitation =
                hrInvitationService.createInvitation(request);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "HR invitation created successfully.");
        response.put("email", invitation.getEmail());
        response.put("token", invitation.getToken());
        response.put("status", invitation.getStatus());
        response.put("createdAt", invitation.getCreatedAt());
        response.put("expiresAt", invitation.getExpiresAt());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyInvitation(
            @RequestParam String token) {

        HRInvitation invitation =
                hrInvitationService.validateInvitation(token);

        if (invitation == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid, expired, or already used HR invitation."
            );
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("valid", true);
        response.put("message", "Valid HR invitation.");
        response.put("email", invitation.getEmail());
        response.put("expiresAt", invitation.getExpiresAt());

        return ResponseEntity.ok(response);
    }
}
