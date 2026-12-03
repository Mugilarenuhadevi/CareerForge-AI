package com.mugila.ai_resume_screening_system.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class SkillGapService {

    // Skills that our system currently checks
    private final List<String> requiredSkills = Arrays.asList(
            "Java",
            "Spring Boot",
            "MySQL",
            "HTML",
            "CSS",
            "JavaScript",
            "React",
            "Python",
            "Git",
            "Docker",
            "AWS"
    );

    public List<String> findMissingSkills(List<String> resumeSkills) {

        List<String> missingSkills = new ArrayList<>();

        if (resumeSkills == null) {
            return requiredSkills;
        }

        // Convert resume skills to lowercase
        List<String> normalizedResumeSkills =
                resumeSkills.stream()
                        .filter(skill -> skill != null)
                        .map(skill -> skill.trim().toLowerCase())
                        .toList();

        for (String requiredSkill : requiredSkills) {

            String normalizedRequiredSkill =
                    requiredSkill.toLowerCase();

            boolean found = false;

            for (String resumeSkill : normalizedResumeSkills) {

                if (resumeSkill.equals(normalizedRequiredSkill)
                        || resumeSkill.contains(normalizedRequiredSkill)
                        || normalizedRequiredSkill.contains(resumeSkill)) {

                    found = true;
                    break;
                }
            }

            if (!found) {
                missingSkills.add(requiredSkill);
            }
        }

        return missingSkills;
    }
}