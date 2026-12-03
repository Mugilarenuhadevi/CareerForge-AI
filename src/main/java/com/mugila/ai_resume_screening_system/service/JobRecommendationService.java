package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.model.JobRecommendation;
import com.mugila.ai_resume_screening_system.repository.JobRecommendationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import com.mugila.ai_resume_screening_system.exception.OllamaUnavailableException;
import org.springframework.stereotype.Service;

@Service
public class JobRecommendationService {

    @Autowired
    private JobRecommendationRepository repository;

    @Autowired
    private OllamaService ollamaService;

    public JobRecommendation recommendJob(String skills, String ownerEmail) {

        System.out.println("====================================");
        System.out.println("JOB RECOMMENDATION SERVICE");
        System.out.println("Skills: " + skills);
        System.out.println("====================================");

        JobRecommendation job = new JobRecommendation();

        job.setSkills(skills);

        job.setOwnerEmail(ownerEmail);

        String prompt = """
                You are an expert software career advisor.

                Candidate skills:
                %s

                Analyze the candidate skills and recommend the most suitable software job.

                IMPORTANT:
                Return the answer EXACTLY using these six headings.
                Do not change the heading names.
                Do not add markdown.
                Do not add any text before JOB.
                Do not add any text after LEARNING_PATH.

                JOB:
                Give one suitable job role.

                COMPANIES:
                Give 3 to 5 companies that commonly hire for this role.

                SALARY:
                Give an approximate salary range in India.

                REASON:
                Explain why this job is suitable for the candidate.

                MISSING_SKILLS:
                List important skills the candidate should learn.

                LEARNING_PATH:
                Give a simple step-by-step learning path.

                The required format is:

                JOB:
                [job role]

                COMPANIES:
                [companies]

                SALARY:
                [salary]

                REASON:
                [reason]

                MISSING_SKILLS:
                [missing skills]

                LEARNING_PATH:
                [learning path]
                """.formatted(skills);

        String aiResponse;

        try {

            aiResponse = ollamaService.askAI(prompt);

        } catch (OllamaUnavailableException e) {

            throw e;

        } catch (Exception e) {

            e.printStackTrace();

            throw new RuntimeException(
                    "Ollama Job Recommendation Failed: "
                            + e.getMessage()
            );
        }

        System.out.println("====================================");
        System.out.println("OLLAMA JOB RESPONSE");
        System.out.println(aiResponse);
        System.out.println("====================================");

        if (aiResponse == null || aiResponse.trim().isEmpty()) {

            throw new RuntimeException(
                    "Ollama returned an empty response."
            );
        }

        // Remove markdown code blocks if Ollama adds them
        aiResponse = aiResponse
                .replace("```text", "")
                .replace("```", "")
                .trim();

        String recommendedJob =
                extract(
                        aiResponse,
                        "JOB:",
                        "COMPANIES:"
                );

        String companies =
                extract(
                        aiResponse,
                        "COMPANIES:",
                        "SALARY:"
                );

        String salary =
                extract(
                        aiResponse,
                        "SALARY:",
                        "REASON:"
                );

        String reason =
                extract(
                        aiResponse,
                        "REASON:",
                        "MISSING_SKILLS:"
                );

        String missingSkills =
                extract(
                        aiResponse,
                        "MISSING_SKILLS:",
                        "LEARNING_PATH:"
                );

        String learningPath =
                extract(
                        aiResponse,
                        "LEARNING_PATH:",
                        null
                );

        System.out.println("====================================");
        System.out.println("EXTRACTED JOB DATA");
        System.out.println("Recommended Job: " + recommendedJob);
        System.out.println("Companies: " + companies);
        System.out.println("Salary: " + salary);
        System.out.println("Reason: " + reason);
        System.out.println("Missing Skills: " + missingSkills);
        System.out.println("Learning Path: " + learningPath);
        System.out.println("====================================");

        job.setRecommendedJob(recommendedJob);
        job.setCompanies(companies);
        job.setSalaryRange(salary);
        job.setReason(reason);
        job.setMissingSkills(missingSkills);
        job.setLearningPath(learningPath);

        return repository.save(job);
    }

    private String extract(
            String text,
            String start,
            String end) {

        if (text == null) {
            return "";
        }

        String upperText = text.toUpperCase();
        String upperStart = start.toUpperCase();

        int startIndex =
                upperText.indexOf(upperStart);

        if (startIndex == -1) {
            return "";
        }

        startIndex += start.length();

        if (end == null) {

            return text
                    .substring(startIndex)
                    .trim();
        }

        String upperEnd = end.toUpperCase();

        int endIndex =
                upperText.indexOf(
                        upperEnd,
                        startIndex
                );

        if (endIndex == -1) {

            return text
                    .substring(startIndex)
                    .trim();
        }

        return text
                .substring(
                        startIndex,
                        endIndex
                )
                .trim();
    }
}