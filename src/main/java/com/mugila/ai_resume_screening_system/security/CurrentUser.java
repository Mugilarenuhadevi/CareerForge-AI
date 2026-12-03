package com.mugila.ai_resume_screening_system.security;

import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/**
 * Small helper used by controllers/services to find out WHO is calling.
 * The identity always comes from the validated JWT (never from a
 * request header or request body, which the client could fake).
 */
@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Email of the logged-in user (JWT subject). */
    public String email(Authentication authentication) {

        if (authentication == null
                || authentication.getName() == null
                || authentication.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Authentication required. Please login again."
            );
        }

        return authentication.getName();
    }

    /** Full user record of the logged-in user. */
    public User user(Authentication authentication) {

        User user = userRepository.findByEmail(email(authentication));

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Account no longer exists. Please login again."
            );
        }

        return user;
    }

    public boolean hasRole(Authentication authentication, String role) {

        if (authentication == null) {
            return false;
        }

        String wanted = "ROLE_" + role.toUpperCase();

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (wanted.equals(authority.getAuthority())) {
                return true;
            }
        }

        return false;
    }

    public boolean isHrOrAdmin(Authentication authentication) {
        return hasRole(authentication, "HR")
                || hasRole(authentication, "ADMIN");
    }
}
