package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.dto.DashboardDTO;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin(origins = "*")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private CurrentUser currentUser;

    @GetMapping
    public DashboardDTO getDashboard(Authentication authentication) {

        return dashboardService.getDashboard(
                currentUser.email(authentication));
    }
}
