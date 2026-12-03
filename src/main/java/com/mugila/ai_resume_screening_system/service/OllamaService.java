package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.dto.OllamaRequest;
import com.mugila.ai_resume_screening_system.dto.OllamaResponse;
import com.mugila.ai_resume_screening_system.exception.OllamaUnavailableException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Service
public class OllamaService {

    @Autowired
    private RestTemplate restTemplate;

    // Configurable in application.properties (defaults match the project setup)
    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.model:qwen2.5:1.5b}")
    private String ollamaModel;

    public String askAI(String prompt) {

        OllamaRequest request =
                new OllamaRequest(
                        ollamaModel,
                        prompt,
                        false
                );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<OllamaRequest> entity =
                new HttpEntity<>(request, headers);

        String url = ollamaBaseUrl + "/api/generate";

        try {

            ResponseEntity<OllamaResponse> response =
                    restTemplate.postForEntity(
                            url,
                            entity,
                            OllamaResponse.class
                    );

            if (response.getBody() == null
                    || response.getBody().getResponse() == null
                    || response.getBody().getResponse().isBlank()) {

                throw new OllamaUnavailableException(
                        "The AI model returned an empty answer. "
                                + "Please try again."
                );
            }

            return response.getBody().getResponse();

        } catch (ResourceAccessException e) {

            // Connection refused / host unreachable / timeout
            throw new OllamaUnavailableException(
                    "The AI service (Ollama) is not running or did not "
                            + "respond. Start it with: ollama serve  "
                            + "and make sure the model is installed: "
                            + "ollama pull " + ollamaModel,
                    e
            );

        } catch (HttpClientErrorException.NotFound e) {

            // Ollama answers 404 when the model has not been pulled
            throw new OllamaUnavailableException(
                    "The AI model '" + ollamaModel + "' is not installed. "
                            + "Install it with: ollama pull " + ollamaModel,
                    e
            );

        } catch (RestClientException e) {

            throw new OllamaUnavailableException(
                    "The AI service returned an error. "
                            + "Check the Ollama window for details.",
                    e
            );
        }
    }

    // ===========================
    // Resume AI
    // ===========================

    public String analyzeResume(String resumeText) {

        String prompt = """
You are an ATS Resume Analyzer.

Analyze this resume.

Return

ATS Score

Summary

Technical Skills

Missing Skills

Strengths

Weaknesses

Suggestions

Recommended Job Roles

Resume

%s
""".formatted(resumeText);

        return askAI(prompt);
    }

    // ===========================
    // GitHub AI
    // ===========================

    public String analyzeGithubProject(String repositoryInfo) {

        String prompt = """
You are a Senior Software Engineer.

Analyze this repository.

%s

Return

Project Summary

Strengths

Weaknesses

Suggestions

Repository Score

Five Interview Questions
""".formatted(repositoryInfo);

        return askAI(prompt);
    }

    // ===========================
    // Portfolio AI
    // ===========================

    public String analyzePortfolio(String portfolioText) {

        String prompt = """
Analyze this portfolio.

%s

Return

Portfolio Score

UI Review

Project Review

Suggestions

Missing Technologies
""".formatted(portfolioText);

        return askAI(prompt);
    }

    // ===========================
    // Career Roadmap
    // ===========================

    public String generateRoadmap(String skills) {

        String prompt = """
Student Skills

%s

Generate

30 Day Roadmap

60 Day Roadmap

90 Day Roadmap

Projects

Courses

Certifications
""".formatted(skills);

        return askAI(prompt);
    }

    // ===========================
    // Interview
    // ===========================

    public String generateInterviewQuestions(String skills) {

        String prompt = """
Generate 5 interview questions.

Skills

%s
""".formatted(skills);

        return askAI(prompt);
    }

    public String evaluateAnswer(String question, String answer) {

        String prompt = """
Question

%s

Candidate Answer

%s

Return

Score /10

Correct Answer

Feedback

Improvement
""".formatted(question, answer);

        return askAI(prompt);
    }

    // ===========================
    // Recruiter AI
    // ===========================

    public String recruiterFeedback(String resumeText) {

        String prompt = """
You are an HR Recruiter.

Review this resume.

%s

Return

Hire / Reject

Reason

Improvements
""".formatted(resumeText);

        return askAI(prompt);
    }

}