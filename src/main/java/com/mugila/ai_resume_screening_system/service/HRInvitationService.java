package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.dto.HRInvitationRequest;
import com.mugila.ai_resume_screening_system.model.HRInvitation;
import com.mugila.ai_resume_screening_system.repository.HRInvitationRepository;
import com.mugila.ai_resume_screening_system.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * The ONE HR invitation implementation of the project.
 * AdminService, the admin dashboard and /hr/invitation/* all use it.
 *
 * Statuses: PENDING -> USED   (HR registered with the token)
 *           PENDING -> EXPIRED (24 hours passed)
 */
@Service
public class HRInvitationService {

    public static final String PENDING = "PENDING";
    public static final String USED = "USED";
    public static final String EXPIRED = "EXPIRED";

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final HRInvitationRepository invitationRepository;
    private final UserRepository userRepository;

    public HRInvitationService(
            HRInvitationRepository invitationRepository,
            UserRepository userRepository) {

        this.invitationRepository = invitationRepository;
        this.userRepository = userRepository;
    }


    // =====================================================
    // CREATE INVITATION
    // =====================================================

    public HRInvitation createInvitation(
            HRInvitationRequest request) {

        if (request == null
                || request.getEmail() == null
                || request.getEmail().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "HR email is required"
            );
        }

        String email = request.getEmail().trim().toLowerCase();

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please enter a valid email address"
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account already exists with this email."
            );
        }

        // Only one live invitation per email
        for (HRInvitation existing :
                invitationRepository.findByEmailAndStatusIgnoreCase(
                        email, PENDING)) {

            if (existing.getExpiresAt() != null
                    && existing.getExpiresAt().isAfter(LocalDateTime.now())) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A pending invitation already exists for this email. "
                                + "Its token is shown in the HR table."
                );
            }
        }

        LocalDateTime now = LocalDateTime.now();

        HRInvitation invitation = new HRInvitation();

        invitation.setEmail(email);
        invitation.setName(trimToNull(request.getName()));
        invitation.setCompany(trimToNull(request.getCompany()));
        invitation.setToken(UUID.randomUUID().toString());
        invitation.setStatus(PENDING);
        invitation.setCreatedAt(now);
        invitation.setExpiresAt(now.plusHours(24));

        return invitationRepository.save(invitation);
    }


    // =====================================================
    // VALIDATE INVITATION
    // Returns the invitation, or null when the token is
    // unknown / used / expired.
    // =====================================================

    public HRInvitation validateInvitation(
            String token) {

        if (token == null || token.isBlank()) {
            return null;
        }

        HRInvitation invitation =
                invitationRepository
                        .findByToken(token.trim())
                        .orElse(null);

        if (invitation == null) {
            return null;
        }

        if (!PENDING.equalsIgnoreCase(invitation.getStatus())) {
            return null;
        }

        if (invitation.getExpiresAt() != null
                && invitation.getExpiresAt()
                .isBefore(LocalDateTime.now())) {

            invitation.setStatus(EXPIRED);
            invitationRepository.save(invitation);

            return null;
        }

        return invitation;
    }


    // =====================================================
    // MARK USED
    // =====================================================

    public void markInvitationUsed(
            HRInvitation invitation) {

        if (invitation == null) {
            return;
        }

        invitation.setStatus(USED);
        invitationRepository.save(invitation);
    }


    private String trimToNull(String value) {

        if (value == null) {
            return null;
        }

        String trimmed = value.trim();

        return trimmed.isEmpty() ? null : trimmed;
    }
}
