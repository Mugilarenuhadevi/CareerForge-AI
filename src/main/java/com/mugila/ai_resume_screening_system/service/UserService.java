package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.HRInvitation;
import com.mugila.ai_resume_screening_system.model.LoginResponse;
import com.mugila.ai_resume_screening_system.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

@Service
public class UserService {

    private static final Logger log =
            LoggerFactory.getLogger(UserService.class);

    private static final int MIN_PASSWORD_LENGTH = 8;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserRepository userRepository;
    private final HRInvitationService hrInvitationService;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            HRInvitationService hrInvitationService,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.hrInvitationService = hrInvitationService;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }


    // =====================================================
    // NORMAL REGISTRATION  (ALWAYS creates a USER)
    // =====================================================

    public User registerUser(User request) {

        if (request == null) {
            throw badRequest("User details are required");
        }

        String name = clean(request.getName());
        String email = cleanEmail(request.getEmail());
        String password = clean(request.getPassword());

        validate(name, email, password);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account already exists with this email."
            );
        }

        /*
         * A brand-new User object is built from the three allowed
         * fields only. Anything else the client sent (id, role,
         * company ...) is ignored, so nobody can register as
         * HR/ADMIN or overwrite an existing account.
         */
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("USER");

        return userRepository.save(user);
    }


    // =====================================================
    // HR REGISTRATION  (needs a valid invitation token)
    // =====================================================

    @Transactional
    public User registerHR(
            User request,
            String invitationToken) {

        if (request == null) {
            throw badRequest("User details are required");
        }

        if (invitationToken == null
                || invitationToken.trim().isEmpty()) {
            throw badRequest("HR invitation token is required");
        }

        String name = clean(request.getName());
        String email = cleanEmail(request.getEmail());
        String password = clean(request.getPassword());

        validate(name, email, password);

        // Reuse the existing invitation system
        HRInvitation invitation =
                hrInvitationService.validateInvitation(
                        invitationToken.trim()
                );

        if (invitation == null) {
            throw badRequest(
                    "Invalid, expired, or already used HR invitation."
            );
        }

        String invitationEmail =
                invitation.getEmail().trim().toLowerCase();

        if (!invitationEmail.equals(email)) {
            throw badRequest(
                    "This invitation is not issued for this email address."
            );
        }

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "An account already exists with this email."
            );
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("HR");
        user.setCompany(invitation.getCompany());

        User saved = userRepository.save(user);

        hrInvitationService.markInvitationUsed(invitation);

        return saved;
    }


    // =====================================================
    // LOGIN
    // =====================================================

    public LoginResponse login(
            String email,
            String password) {

        if (email == null || password == null
                || email.isBlank() || password.isBlank()) {
            throw badRequest("Email and password are required");
        }

        email = email.trim().toLowerCase();
        password = password.trim();

        User user = userRepository.findByEmail(email);

        // Same message for "no such user" and "wrong password"
        if (user == null || !passwordMatches(user, password)) {
            log.info("Login failed for {}", email);
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        String role = user.getRole();

        if (role == null || role.isBlank()) {
            role = "USER";
        }

        String token =
                jwtService.generateToken(user.getEmail(), role);

        log.info("Login success: {} ({})", user.getEmail(), role);

        LoginResponse response = new LoginResponse();
        response.setId(user.getId());
        response.setMessage("Login Success");
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setRole(role);
        response.setToken(token);

        return response;
    }


    // =====================================================
    // PASSWORD CHECK  (BCrypt, with legacy plain-text upgrade)
    // =====================================================

    private boolean passwordMatches(User user, String rawPassword) {

        String stored = user.getPassword();

        if (stored == null || stored.isEmpty()) {
            return false;
        }

        // Normal case: BCrypt hash
        if (stored.startsWith("$2")) {
            return passwordEncoder.matches(rawPassword, stored);
        }

        /*
         * Legacy account created before password hashing was added.
         * Compare in constant time; on success store a BCrypt hash so
         * the plain-text password disappears from the database.
         */
        boolean legacyMatch = MessageDigest.isEqual(
                stored.getBytes(StandardCharsets.UTF_8),
                rawPassword.getBytes(StandardCharsets.UTF_8)
        );

        if (legacyMatch) {
            user.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(user);
            log.info("Upgraded legacy password to BCrypt for {}",
                    user.getEmail());
        }

        return legacyMatch;
    }


    // =====================================================
    // HELPERS
    // =====================================================

    private void validate(String name, String email, String password) {

        if (name == null || name.isEmpty()) {
            throw badRequest("Name is required");
        }

        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw badRequest("A valid email address is required");
        }

        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            throw badRequest("Password must be at least "
                    + MIN_PASSWORD_LENGTH + " characters long");
        }
    }

    private String clean(String value) {
        return value == null ? null : value.trim();
    }

    private String cleanEmail(String value) {
        return value == null ? null : value.trim().toLowerCase();
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
