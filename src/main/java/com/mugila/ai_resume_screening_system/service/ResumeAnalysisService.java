package com.mugila.ai_resume_screening_system.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ResumeAnalysisService {

    @Autowired
    private OllamaService ollamaService;

    public String analyzeResume(String resumeText) {

        String prompt = """
You are an ATS Resume Analyzer.

Analyze the following resume carefully.

Resume:

%s

Return ONLY in the following format.

ATS Score:
(Score out of 100)

Summary:

Technical Skills:

Missing Skills:

Strengths:

Weaknesses:

Suggestions:

Recommended Job Roles:
""".formatted(resumeText);

        return ollamaService.askAI(prompt);
    }
}