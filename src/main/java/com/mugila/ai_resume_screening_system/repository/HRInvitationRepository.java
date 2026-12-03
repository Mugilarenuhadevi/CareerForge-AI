package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.HRInvitation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HRInvitationRepository
        extends JpaRepository<HRInvitation, Long> {

    Optional<HRInvitation> findByToken(String token);

    boolean existsByToken(String token);

    boolean existsByEmail(String email);

    List<HRInvitation> findByStatusIgnoreCase(String status);

    List<HRInvitation> findByEmailAndStatusIgnoreCase(String email, String status);
}
