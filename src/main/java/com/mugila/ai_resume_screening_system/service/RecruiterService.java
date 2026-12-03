package com.mugila.ai_resume_screening_system.service;

import org.springframework.stereotype.Service;

@Service
public class RecruiterService {

    public String getDecision(int score) {

        if (score >= 80) {
            return "Hire";
        } else if (score >= 60) {
            return "Maybe";
        } else {
            return "Reject";
        }
    }
}