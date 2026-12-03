package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.model.Resume;
import com.mugila.ai_resume_screening_system.repository.ResumeRepository;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;

    private final SkillGapService skillGapService;


    public ResumeService(
            ResumeRepository resumeRepository,
            SkillGapService skillGapService) {

        this.resumeRepository = resumeRepository;
        this.skillGapService = skillGapService;
    }


    // =========================================================
    // SAVE RESUME
    // =========================================================

    public Resume saveResume(Resume resume) {

        return resumeRepository.save(resume);
    }


    // =========================================================
    // GET ALL RESUMES
    // =========================================================

    public List<Resume> getAllResumes() {

        List<Resume> resumes =
                resumeRepository.findAll();

        for (Resume resume : resumes) {

            prepareResumeAnalysis(resume);
        }

        return resumes;
    }


    // =========================================================
    // UPDATE RESUME
    // =========================================================

    public Resume updateResume(
            Long id,
            Resume newResume) {

        Resume existing =
                resumeRepository.findById(id)
                        .orElse(null);

        if (existing != null) {

            existing.setName(
                    newResume.getName()
            );

            existing.setEmail(
                    newResume.getEmail()
            );

            existing.setSkills(
                    newResume.getSkills()
            );

            return resumeRepository.save(existing);
        }

        return null;
    }


    // =========================================================
    // CALCULATE RESUME SCORE
    // =========================================================

    public int calculateScore(String resumeText) {

        if (resumeText == null ||
                resumeText.isBlank()) {

            return 0;
        }

        String text =
                resumeText.toLowerCase();

        int score = 0;


        // Java
        if (text.contains("java")) {
            score += 15;
        }


        // Spring Boot
        if (text.contains("spring boot")
                || text.contains("spring")) {

            score += 15;
        }


        // MySQL
        if (text.contains("mysql")
                || text.contains("my sql")) {

            score += 10;
        }


        // HTML
        if (text.contains("html")) {
            score += 10;
        }


        // CSS
        if (text.contains("css")) {
            score += 10;
        }


        // JavaScript
        if (text.contains("javascript")
                || text.contains("java script")) {

            score += 10;
        }


        // React
        if (text.contains("react")) {
            score += 5;
        }


        // Python
        if (text.contains("python")) {
            score += 5;
        }


        // Git
        if (text.contains("git")
                || text.contains("github")) {

            score += 5;
        }


        // Docker
        if (text.contains("docker")) {
            score += 5;
        }


        // AWS
        if (text.contains("aws")
                || text.contains("amazon web services")) {

            score += 5;
        }


        return Math.min(score, 100);
    }


    // =========================================================
    // EXTRACT SKILLS
    // =========================================================

    public List<String> extractSkills(String resumeText) {

        List<String> skills =
                new ArrayList<>();

        if (resumeText == null ||
                resumeText.isBlank()) {

            return skills;
        }

        String text =
                resumeText.toLowerCase();


        // Java
        if (text.contains("java")) {
            skills.add("Java");
        }


        // Spring Boot
        if (text.contains("spring boot")
                || text.contains("spring")) {

            skills.add("Spring Boot");
        }


        // MySQL
        if (text.contains("mysql")
                || text.contains("my sql")) {

            skills.add("MySQL");
        }


        // HTML
        if (text.contains("html")) {
            skills.add("HTML");
        }


        // CSS
        if (text.contains("css")) {
            skills.add("CSS");
        }


        // JavaScript
        if (text.contains("javascript")
                || text.contains("java script")) {

            skills.add("JavaScript");
        }


        // React
        if (text.contains("react")) {
            skills.add("React");
        }


        // Python
        if (text.contains("python")) {
            skills.add("Python");
        }


        // Git
        if (text.contains("git")
                || text.contains("github")) {

            skills.add("Git");
        }


        // Docker
        if (text.contains("docker")) {
            skills.add("Docker");
        }


        // AWS
        if (text.contains("aws")
                || text.contains("amazon web services")) {

            skills.add("AWS");
        }


        return skills;
    }


    // =========================================================
    // EXTRACT PDF TEXT
    // =========================================================

    public String extractText(String filePath) {

        if (filePath == null || filePath.isBlank()) {
            return "";
        }

        File file = new File(filePath);

        if (!file.exists()) {
            return "";
        }

        // try-with-resources always closes the PDF, even on errors
        try (PDDocument document = Loader.loadPDF(file)) {

            PDFTextStripper pdfStripper = new PDFTextStripper();

            String text = pdfStripper.getText(document);

            return text == null ? "" : text.trim();

        } catch (Exception e) {

            // message only - never the resume content
            System.err.println("PDF text extraction failed: "
                    + e.getMessage());

            return "";
        }
    }

    public Resume getResumeById(Long id) {

        return resumeRepository
                .findById(id)
                .orElse(null);
    }


    // =========================================================
    // RANK RESUMES
    // =========================================================

    public List<Resume> getRankedResumes() {

        List<Resume> resumes =
                resumeRepository.findAll();


        for (Resume resume : resumes) {

            prepareResumeAnalysis(resume);
        }


        resumes.sort(
                (a, b) ->
                        Integer.compare(
                                b.getScore() == null
                                        ? 0
                                        : b.getScore(),

                                a.getScore() == null
                                        ? 0
                                        : a.getScore()
                        )
        );


        return resumes;
    }


    // =========================================================
    // PREPARE RESUME ANALYSIS
    // =========================================================

    public void prepareResumeAnalysis(
            Resume resume) {

        if (resume == null) {
            return;
        }


        // -----------------------------------------------------
        // IMPORTANT:
        // Read the ORIGINAL PDF text.
        // Do NOT use resume.getSkills().
        // -----------------------------------------------------

        String resumeText = "";


        if (resume.getFilePath() != null &&
                !resume.getFilePath().isBlank()) {

            resumeText =
                    extractText(
                            resume.getFilePath()
                    );
        }


        // -----------------------------------------------------
        // If PDF cannot be read, use existing skills
        // -----------------------------------------------------

        if (resumeText == null ||
                resumeText.isBlank()) {

            resumeText =
                    resume.getSkills();

            if (resumeText == null) {
                resumeText = "";
            }
        }


        // -----------------------------------------------------
        // EXTRACT SKILLS
        // -----------------------------------------------------

        List<String> extractedSkills =
                extractSkills(resumeText);


        resume.setSkills(
                String.join(
                        ", ",
                        extractedSkills
                )
        );


        // -----------------------------------------------------
        // SCORE
        // -----------------------------------------------------

        int score =
                calculateScore(resumeText);


        resume.setScore(score);


        // -----------------------------------------------------
        // MISSING SKILLS
        // -----------------------------------------------------

        List<String> missingSkills =
                skillGapService.findMissingSkills(
                        extractedSkills
                );


        resume.setMissingSkills(
                String.join(
                        ", ",
                        missingSkills
                )
        );


        // -----------------------------------------------------
        // SUGGESTIONS
        // -----------------------------------------------------

        resume.setSuggestions(
                generateSuggestions(
                        missingSkills
                )
        );
    }


    // =========================================================
    // GENERATE SUGGESTIONS
    // =========================================================

    public String generateSuggestions(
            List<String> missingSkills) {

        if (missingSkills == null ||
                missingSkills.isEmpty()) {

            return "Excellent! Your resume contains all the required skills. Continue building projects and gaining practical experience.";
        }


        StringBuilder suggestions =
                new StringBuilder();


        suggestions.append(
                "To improve your resume and career readiness, consider learning: "
        );


        suggestions.append(
                String.join(
                        ", ",
                        missingSkills
                )
        );


        suggestions.append(
                ". Add practical projects, certifications, or internship experience related to these skills."
        );


        return suggestions.toString();
    }


    // =========================================================
    // DELETE
    // =========================================================

    public void deleteResume(Long id) {

        resumeRepository.deleteById(id);
    }


    // =========================================================
    // AI ANALYSIS
    // =========================================================

    public String analyzeResume(Long id) {

        Resume resume =
                getResumeById(id);


        if (resume == null) {

            return "Resume Not Found";
        }


        String resumeText =
                extractText(
                        resume.getFilePath()
                );


        return resumeText;
    }
}