package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.dto.AdminHRResponse;
import com.mugila.ai_resume_screening_system.dto.AdminInvitationRequest;
import com.mugila.ai_resume_screening_system.dto.AdminInvitationResponse;
import com.mugila.ai_resume_screening_system.dto.AdminStatsResponse;
import com.mugila.ai_resume_screening_system.dto.AdminUserResponse;
import com.mugila.ai_resume_screening_system.dto.HRInvitationRequest;
import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.HRInvitation;
import com.mugila.ai_resume_screening_system.repository.HRInvitationRepository;
import com.mugila.ai_resume_screening_system.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final HRInvitationRepository invitationRepository;
    private final HRInvitationService hrInvitationService;

    public AdminService(
            UserRepository userRepository,
            HRInvitationRepository invitationRepository,
            HRInvitationService hrInvitationService) {

        this.userRepository = userRepository;
        this.invitationRepository = invitationRepository;
        this.hrInvitationService = hrInvitationService;
    }


    // =====================================================
    // USERS  (never contains passwords)
    // =====================================================

    public List<AdminUserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }


    // =====================================================
    // HR MANAGEMENT TABLE
    // active HR accounts + invitations that are not used yet
    // =====================================================

    public List<AdminHRResponse> getAllHR() {

        List<AdminHRResponse> rows = new ArrayList<>();

        // 1) invitations still waiting (PENDING / EXPIRED)
        LocalDateTime now = LocalDateTime.now();

        List<HRInvitation> invitations = new ArrayList<>();
        invitations.addAll(
                invitationRepository.findByStatusIgnoreCase(
                        HRInvitationService.PENDING));
        invitations.addAll(
                invitationRepository.findByStatusIgnoreCase(
                        HRInvitationService.EXPIRED));

        for (HRInvitation invitation : invitations) {

            boolean expired =
                    HRInvitationService.EXPIRED.equalsIgnoreCase(
                            invitation.getStatus())
                            || (invitation.getExpiresAt() != null
                            && invitation.getExpiresAt().isBefore(now));

            rows.add(new AdminHRResponse(
                    invitation.getId(),
                    invitation.getName(),
                    invitation.getEmail(),
                    "HR",
                    invitation.getCompany(),
                    expired
                            ? HRInvitationService.EXPIRED
                            : HRInvitationService.PENDING,
                    invitation.getToken(),
                    invitation.getExpiresAt()
            ));
        }

        // 2) real HR accounts
        for (User user : userRepository.findByRole("HR")) {

            rows.add(new AdminHRResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getCompany(),
                    "ACTIVE",
                    null,
                    null
            ));
        }

        return rows;
    }


    // =====================================================
    // DASHBOARD STATISTICS
    // =====================================================

    public AdminStatsResponse getStats() {

        LocalDateTime now = LocalDateTime.now();

        long pending =
                invitationRepository
                        .findByStatusIgnoreCase(HRInvitationService.PENDING)
                        .stream()
                        .filter(invitation ->
                                invitation.getExpiresAt() == null
                                        || invitation.getExpiresAt().isAfter(now))
                        .count();

        return new AdminStatsResponse(
                userRepository.countByRole("USER"),
                userRepository.countByRole("HR"),
                userRepository.countByRole("ADMIN"),
                pending
        );
    }


    // =====================================================
    // INVITE HR  (uses the existing HRInvitationService)
    // =====================================================

    public AdminInvitationResponse inviteHR(
            AdminInvitationRequest request) {

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invitation details are required"
            );
        }

        HRInvitationRequest hrRequest = new HRInvitationRequest();
        hrRequest.setName(request.getName());
        hrRequest.setEmail(request.getEmail());
        hrRequest.setCompany(request.getCompany());

        HRInvitation invitation =
                hrInvitationService.createInvitation(hrRequest);

        return new AdminInvitationResponse(
                "HR invitation created. Give this token to the HR "
                        + "(valid for 24 hours).",
                invitation.getEmail(),
                invitation.getToken(),
                invitation.getStatus(),
                invitation.getExpiresAt()
        );
    }


    private AdminUserResponse toUserResponse(User user) {

        return new AdminUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
