package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.dto.HRRegistrationRequest;
import com.mugila.ai_resume_screening_system.dto.AdminUserResponse;
import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.LoginResponse;
import com.mugila.ai_resume_screening_system.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // =====================================================
    // NORMAL USER REGISTRATION
    //
    // Always creates role USER. Any "role" or "id" sent by the
    // client is ignored by UserService.
    // =====================================================

    @PostMapping("/register")
    public ResponseEntity<AdminUserResponse> register(
            @RequestBody User user) {

        User saved = userService.registerUser(user);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(saved));
    }

    // =====================================================
    // HR REGISTRATION (invitation token required)
    // =====================================================

    @PostMapping("/register/hr")
    public ResponseEntity<AdminUserResponse> registerHR(
            @RequestBody HRRegistrationRequest request) {

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());

        User saved = userService.registerHR(
                user,
                request.getInvitationToken()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(saved));
    }

    // =====================================================
    // LOGIN
    // =====================================================

    @PostMapping("/login")
    public LoginResponse login(
            @RequestBody User user) {

        return userService.login(
                user.getEmail(),
                user.getPassword()
        );
    }

    private AdminUserResponse toResponse(User user) {
        return new AdminUserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
