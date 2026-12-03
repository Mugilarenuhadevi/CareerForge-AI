package com.mugila.ai_resume_screening_system.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class GithubApiService {

    @Value("${github.token:}")
    private String githubToken;

    private final RestTemplate restTemplate = new RestTemplate();

    public Map<String, Object> getRepositoryDetails(String githubUrl) {

        System.out.println("====================================");
        System.out.println("GITHUB URL RECEIVED: " + githubUrl);
        System.out.println("====================================");

        if (githubUrl == null || githubUrl.trim().isEmpty()) {
            throw new RuntimeException("GitHub URL is empty.");
        }

        githubUrl = githubUrl.trim();

        // Remove trailing slash
        while (githubUrl.endsWith("/")) {
            githubUrl = githubUrl.substring(0, githubUrl.length() - 1);
        }

        // Remove .git if user enters a Git clone URL
        if (githubUrl.endsWith(".git")) {
            githubUrl = githubUrl.substring(0, githubUrl.length() - 4);
        }

        // Check GitHub URL
        if (!githubUrl.startsWith("https://github.com/")
                && !githubUrl.startsWith("http://github.com/")) {

            throw new RuntimeException(
                    "Invalid GitHub URL. Please enter a repository URL like: " +
                            "https://github.com/username/repository"
            );
        }

        // Remove GitHub domain
        String repoPath = githubUrl
                .replace("https://github.com/", "")
                .replace("http://github.com/", "");

        // Remove accidental extra slash
        while (repoPath.startsWith("/")) {
            repoPath = repoPath.substring(1);
        }

        // Repository URL must contain username/repository
        String[] parts = repoPath.split("/");

        if (parts.length < 2) {
            throw new RuntimeException(
                    "Please enter a GitHub repository URL, not a GitHub profile URL."
            );
        }

        String username = parts[0];
        String repository = parts[1];

        String apiUrl =
                "https://api.github.com/repos/"
                        + username
                        + "/"
                        + repository;

        System.out.println("GITHUB API URL: " + apiUrl);

        // ====================================
        // HEADERS
        // ====================================

        HttpHeaders headers = new HttpHeaders();

        headers.set("Accept", "application/vnd.github+json");
        headers.set("X-GitHub-Api-Version", "2022-11-28");
        headers.set("User-Agent", "AI-Resume-Screening-System");

        // Use token if available
        if (githubToken != null && !githubToken.trim().isEmpty()) {

            headers.setBearerAuth(githubToken.trim());

            System.out.println("GitHub Token: FOUND");

        } else {

            System.out.println(
                    "GitHub Token: NOT FOUND - using public API"
            );
        }

        HttpEntity<String> entity =
                new HttpEntity<>(headers);

        // ====================================
        // CALL GITHUB API
        // ====================================

        try {

            ResponseEntity<Map> response =
                    restTemplate.exchange(
                            apiUrl,
                            HttpMethod.GET,
                            entity,
                            Map.class
                    );

            System.out.println(
                    "GitHub API STATUS: "
                            + response.getStatusCode()
            );

            if (response.getBody() == null) {
                throw new RuntimeException(
                        "GitHub returned empty repository data."
                );
            }

            System.out.println("GitHub repository found successfully.");

            return response.getBody();

        } catch (HttpClientErrorException.NotFound e) {

            throw new RuntimeException(
                    "GitHub repository not found. " +
                            "Please check the username and repository name."
            );

        } catch (HttpClientErrorException.Forbidden e) {

            throw new RuntimeException(
                    "GitHub API access forbidden. " +
                            "The GitHub API rate limit may have been exceeded."
            );

        } catch (HttpClientErrorException.Unauthorized e) {

            throw new RuntimeException(
                    "GitHub authentication failed. " +
                            "Please check your GitHub token."
            );

        } catch (HttpClientErrorException e) {

            throw new RuntimeException(
                    "GitHub API error: "
                            + e.getStatusCode()
            );

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Unable to connect to GitHub API: "
                            + e.getMessage()
            );
        }
    }
}