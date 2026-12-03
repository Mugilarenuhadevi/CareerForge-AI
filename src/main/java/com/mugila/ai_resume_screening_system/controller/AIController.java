package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.service.OllamaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
@CrossOrigin(origins = "*")
public class AIController {

    @Autowired
    private OllamaService ollamaService;

    @GetMapping("/test")
    public String testAI(@RequestParam String prompt) {

        return ollamaService.askAI(prompt);

    }
}