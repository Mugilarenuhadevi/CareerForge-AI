package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.model.GithubReview;
import com.mugila.ai_resume_screening_system.repository.GithubReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.mugila.ai_resume_screening_system.exception.OllamaUnavailableException;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class GithubReviewService {

    @Autowired
    private GithubReviewRepository repository;

    @Autowired
    private GithubApiService githubApiService;

    @Autowired
    private OllamaService ollamaService;

    public GithubReview reviewProject(String githubUrl, String ownerEmail) {

        System.out.println("====================================");
        System.out.println("GITHUB URL RECEIVED:");
        System.out.println(githubUrl);
        System.out.println("====================================");

        // Validate URL
        if (githubUrl == null || githubUrl.trim().isEmpty()) {
            throw new RuntimeException("GitHub URL cannot be empty");
        }

        githubUrl = githubUrl.trim();

        if (!githubUrl.startsWith("https://github.com/")) {
            throw new RuntimeException(
                    "Please enter a valid GitHub repository URL"
            );
        }

        try {

            // ====================================
            // GET GITHUB REPOSITORY DETAILS
            // ====================================

            Map<String, Object> repo =
                    githubApiService.getRepositoryDetails(githubUrl);

            if (repo == null || repo.isEmpty()) {
                throw new RuntimeException(
                        "GitHub repository details not found"
                );
            }

            System.out.println("========== GITHUB DATA ==========");
            System.out.println(repo);
            System.out.println("=================================");

            GithubReview review = new GithubReview();
            review.setOwnerEmail(ownerEmail);

            review.setGithubUrl(githubUrl);

            // Repository name
            Object name = repo.get("name");

            if (name != null) {
                review.setRepositoryName(name.toString());
            } else {
                review.setRepositoryName("Unknown Repository");
            }

            // Description
            Object description = repo.get("description");

            if (description != null) {
                review.setDescription(description.toString());
            } else {
                review.setDescription("No description available");
            }

            // Programming language
            Object language = repo.get("language");

            if (language != null) {
                review.setLanguage(language.toString());
            } else {
                review.setLanguage("Not specified");
            }

            // Stars
            Object stars = repo.get("stargazers_count");

            if (stars instanceof Number) {
                review.setStars(((Number) stars).intValue());
            } else {
                review.setStars(0);
            }

            // Forks
            Object forks = repo.get("forks_count");

            if (forks instanceof Number) {
                review.setForks(((Number) forks).intValue());
            } else {
                review.setForks(0);
            }

            // ====================================
            // CREATE AI PROMPT
            // ====================================

            String prompt = """
                    You are a Senior Software Engineer.

                    Analyze this GitHub Repository.

                    Repository Name:
                    %s

                    Description:
                    %s

                    Language:
                    %s

                    Stars:
                    %s

                    Forks:
                    %s

                    Return ONLY in this format.

                    SUMMARY:
                    <summary>

                    STRENGTHS:
                    <strengths>

                    WEAKNESSES:
                    <weaknesses>

                    SUGGESTIONS:
                    <suggestions>

                    INTERVIEW_QUESTIONS:
                    <5 interview questions>

                    Do not return anything except this format.
                    """.formatted(
                    review.getRepositoryName(),
                    review.getDescription(),
                    review.getLanguage(),
                    review.getStars(),
                    review.getForks()
            );

            // ====================================
            // CALL OLLAMA AI
            // ====================================

            System.out.println("========== CALLING OLLAMA ==========");

            String aiResponse = ollamaService.askAI(prompt);

            if (aiResponse == null || aiResponse.trim().isEmpty()) {

                throw new RuntimeException(
                        "Ollama returned an empty response"
                );
            }

            System.out.println("========== AI RESPONSE ==========");
            System.out.println(aiResponse);
            System.out.println("=================================");

            // ====================================
            // EXTRACT AI RESULTS
            // ====================================

            review.setAiSummary(
                    extract(
                            aiResponse,
                            "SUMMARY:",
                            "STRENGTHS:"
                    )
            );

            review.setStrengths(
                    extract(
                            aiResponse,
                            "STRENGTHS:",
                            "WEAKNESSES:"
                    )
            );

            review.setWeaknesses(
                    extract(
                            aiResponse,
                            "WEAKNESSES:",
                            "SUGGESTIONS:"
                    )
            );

            review.setSuggestions(
                    extract(
                            aiResponse,
                            "SUGGESTIONS:",
                            "INTERVIEW_QUESTIONS:"
                    )
            );

            review.setInterviewQuestions(
                    extract(
                            aiResponse,
                            "INTERVIEW_QUESTIONS:",
                            null
                    )
            );

            // ====================================
            // SAVE REVIEW
            // ====================================

            review.setGithubScore(calculateGithubScore(review));

            GithubReview savedReview =
                    repository.save(review);

            System.out.println("========== GITHUB REVIEW SAVED ==========");
            System.out.println(
                    "Review ID: " + savedReview.getId()
            );
            System.out.println("=========================================");

            return savedReview;

        } catch (OllamaUnavailableException e) {
            throw e;
        } catch (Exception e) {

            System.out.println("====================================");
            System.out.println("GITHUB REVIEW ERROR");
            System.out.println(e.getMessage());
            e.printStackTrace();
            System.out.println("====================================");

            throw new RuntimeException(
                    "GitHub Review Failed: " + e.getMessage()
            );
        }
    }


    // ====================================
    // SIMPLE, TRANSPARENT SCORE (0-100)
    // 40 base + description 15 + language 15
    // + stars (max 15) + forks (max 15)
    // ====================================
    private int calculateGithubScore(GithubReview review) {

        int score = 40;

        if (review.getDescription() != null
                && !review.getDescription().equals("No description available")) {
            score += 15;
        }

        if (review.getLanguage() != null
                && !review.getLanguage().equals("Not specified")) {
            score += 15;
        }

        score += Math.min(review.getStars(), 15);
        score += Math.min(review.getForks(), 15);

        return Math.min(score, 100);
    }

    // ====================================
    // EXTRACT AI SECTION
    // ====================================

    private String extract(
            String text,
            String start,
            String end) {

        if (text == null) {
            return "";
        }

        int startIndex = text.indexOf(start);

        if (startIndex == -1) {
            return "";
        }

        startIndex += start.length();

        if (end == null) {
            return text.substring(startIndex).trim();
        }

        int endIndex =
                text.indexOf(end, startIndex);

        if (endIndex == -1) {
            return text.substring(startIndex).trim();
        }

        return text
                .substring(startIndex, endIndex)
                .trim();
    }
}