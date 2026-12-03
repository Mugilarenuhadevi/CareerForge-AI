package com.mugila.ai_resume_screening_system.service;

import com.mugila.ai_resume_screening_system.model.InterviewAnswer;
import com.mugila.ai_resume_screening_system.model.InterviewQuestion;
import com.mugila.ai_resume_screening_system.model.InterviewResult;
import com.mugila.ai_resume_screening_system.repository.InterviewAnswerRepository;
import com.mugila.ai_resume_screening_system.repository.InterviewQuestionRepository;
import com.mugila.ai_resume_screening_system.repository.InterviewResultRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class InterviewService {

    @Autowired
    private OllamaService ollamaService;

    @Autowired
    private InterviewQuestionRepository questionRepository;

    @Autowired
    private InterviewAnswerRepository answerRepository;

    @Autowired
    private InterviewResultRepository resultRepository;


    // =========================================================
    // GENERATE INTERVIEW QUESTIONS
    // =========================================================

    public List<InterviewQuestion> generateQuestions(
            String skills,
            Long resumeId,
            Long userId) {

        String prompt = """
                You are a professional technical interviewer.

                Generate exactly 5 technical interview questions
                based on these candidate skills:

                %s

                STRICT RULES:

                1. Generate exactly 5 questions.
                2. Return ONLY the questions.
                3. Each question must be on a separate line.
                4. Number them as 1., 2., 3., 4., 5.
                5. Do NOT provide answers.
                6. Do NOT provide explanations.
                7. Do NOT provide titles.
                8. Do NOT provide theory sections.
                9. Do NOT provide practical sections.
                10. Do NOT provide coding sections.
                11. Do NOT write "Question 1".
                12. Do NOT use markdown.
                13. Do NOT add introduction or conclusion.

                Example format:

                1. What is inheritance in Java?
                2. What is dependency injection in Spring Boot?
                3. What is a REST API?
                4. What is a primary key in MySQL?
                5. What is the difference between GET and POST?

                Candidate Skills:
                %s
                """.formatted(skills, skills);

        System.out.println("==========================================");
        System.out.println("GENERATING INTERVIEW QUESTIONS");
        System.out.println("Skills: " + skills);
        System.out.println("==========================================");

        String aiResponse = ollamaService.askAI(prompt);

        System.out.println("========== RAW AI RESPONSE ==========");
        System.out.println(aiResponse);
        System.out.println("=====================================");

        List<String> questionTexts =
                extractQuestions(aiResponse);

        List<InterviewQuestion> questions =
                new ArrayList<>();

        for (String questionText : questionTexts) {

            InterviewQuestion question =
                    new InterviewQuestion();

            question.setResumeId(resumeId);

            question.setQuestionText(
                    questionText
            );

            question.setCategory(
                    "Technical"
            );

            InterviewQuestion savedQuestion =
                    questionRepository.save(question);

            questions.add(savedQuestion);
        }

        System.out.println(
                "Questions saved: " + questions.size()
        );

        return questions;
    }


    // =========================================================
    // CLEAN AI QUESTIONS
    // =========================================================

    private List<String> extractQuestions(
            String response) {

        List<String> questions =
                new ArrayList<>();

        if (response == null ||
                response.isBlank()) {

            return questions;
        }

        String[] lines =
                response.split("\\r?\\n");

        for (String line : lines) {

            String cleaned =
                    line.trim();

            // Remove markdown
            cleaned =
                    cleaned.replace("**", "");

            cleaned =
                    cleaned.replace("__", "");

            cleaned =
                    cleaned.replace("`", "");

            /*
             * Accept:
             *
             * 1. What is Java?
             * 2) What is Spring Boot?
             */

            if (!cleaned.matches(
                    "^\\d+[.)]\\s+.+")) {

                continue;
            }

            // Remove question number
            cleaned =
                    cleaned.replaceFirst(
                            "^\\d+[.)]\\s*",
                            ""
                    ).trim();

            if (cleaned.isBlank()) {
                continue;
            }

            String lower =
                    cleaned.toLowerCase();

            // Remove unwanted AI sections
            if (lower.startsWith("title:")) {
                continue;
            }

            if (lower.startsWith("theory:")) {
                continue;
            }

            if (lower.startsWith("theory/concepts:")) {
                continue;
            }

            if (lower.startsWith("practical:")) {
                continue;
            }

            if (lower.startsWith("practical concept:")) {
                continue;
            }

            if (lower.startsWith("coding:")) {
                continue;
            }

            if (lower.startsWith("answer:")) {
                continue;
            }

            if (lower.startsWith("explanation:")) {
                continue;
            }

            if (!questions.contains(cleaned)) {

                questions.add(cleaned);
            }

            if (questions.size() >= 5) {
                break;
            }
        }

        return questions;
    }


    // =========================================================
    // GET QUESTIONS BY RESUME ID
    // =========================================================

    public List<InterviewQuestion> getQuestions(
            Long resumeId) {

        return questionRepository
                .findByResumeId(resumeId);
    }


    // =========================================================
    // EVALUATE ANSWER
    // =========================================================

    public EvaluationResponse evaluateAnswer(
            Long questionId,
            Long userId,
            String question,
            String answer) {

        String prompt = """
                You are an expert technical interviewer.

                Evaluate the candidate's answer.

                Interview Question:
                %s

                Candidate Answer:
                %s

                Return ONLY in this format:

                Score: X/10

                Strengths:
                - Point 1
                - Point 2

                Weaknesses:
                - Point 1
                - Point 2

                Correct Answer:
                Give a short correct explanation.

                Suggestions:
                - Point 1
                - Point 2

                Do not include unnecessary content.
                """.formatted(
                question,
                answer
        );

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "EVALUATING INTERVIEW ANSWER"
        );

        System.out.println(
                "Question: " + question
        );

        System.out.println(
                "Answer: " + answer
        );

        System.out.println(
                "=========================================="
        );

        String aiResponse =
                ollamaService.askAI(prompt);

        System.out.println(
                "========== AI EVALUATION =========="
        );

        System.out.println(aiResponse);

        System.out.println(
                "==================================="
        );

        Integer score =
                extractScore(aiResponse);


        // =====================================================
        // SAVE ANSWER
        // =====================================================

        InterviewAnswer interviewAnswer =
                new InterviewAnswer();

        interviewAnswer.setQuestionId(
                questionId
        );

        interviewAnswer.setUserId(
                userId
        );

        interviewAnswer.setAnswerText(
                answer
        );

        interviewAnswer.setScore(
                score
        );

        interviewAnswer.setFeedback(
                aiResponse
        );

        answerRepository.save(
                interviewAnswer
        );


        // =====================================================
        // UPDATE RESULT
        // =====================================================

        if (userId != null) {

            updateInterviewResult(
                    userId
            );
        }


        // =====================================================
        // RETURN RESPONSE
        // =====================================================

        EvaluationResponse response =
                new EvaluationResponse();

        response.setScore(score);

        response.setFeedback(
                aiResponse
        );

        return response;
    }


    // =========================================================
    // EXTRACT SCORE
    // =========================================================

    private Integer extractScore(
            String response) {

        if (response == null) {
            return 0;
        }

        Pattern pattern =
                Pattern.compile(
                        "Score\\s*:\\s*(\\d+)\\s*/\\s*10",
                        Pattern.CASE_INSENSITIVE
                );

        Matcher matcher =
                pattern.matcher(response);

        if (matcher.find()) {

            try {

                int score =
                        Integer.parseInt(
                                matcher.group(1)
                        );

                if (score < 0) {
                    return 0;
                }

                if (score > 10) {
                    return 10;
                }

                return score;

            } catch (Exception e) {

                return 0;
            }
        }

        return 0;
    }


    // =========================================================
    // GET USER ANSWERS
    // =========================================================

    public List<InterviewAnswer> getUserAnswers(
            Long userId) {

        return answerRepository
                .findByUserId(userId);
    }


    // =========================================================
    // UPDATE INTERVIEW RESULT
    // =========================================================

    private void updateInterviewResult(
            Long userId) {

        List<InterviewAnswer> answers =
                answerRepository
                        .findByUserId(userId);

        if (answers == null ||
                answers.isEmpty()) {

            return;
        }

        double totalScore = 0;

        int validAnswers = 0;

        for (InterviewAnswer answer :
                answers) {

            if (answer.getScore() != null) {

                totalScore +=
                        answer.getScore();

                validAnswers++;
            }
        }

        if (validAnswers == 0) {
            return;
        }

        double averageScore =
                totalScore /
                        validAnswers;

        averageScore =
                Math.round(
                        averageScore * 100.0
                ) / 100.0;


        InterviewResult result =
                resultRepository
                        .findByUserId(userId)
                        .orElseGet(
                                InterviewResult::new
                        );

        result.setUserId(userId);

        result.setTotalQuestions(
                validAnswers
        );

        result.setAverageScore(
                averageScore
        );

        result.setPerformance(
                getPerformance(
                        averageScore
                )
        );

        result.setFeedback(
                generateOverallFeedback(
                        averageScore
                )
        );

        resultRepository.save(result);


        System.out.println(
                "Interview Result Updated"
        );

        System.out.println(
                "Average Score: "
                        + averageScore
        );

        System.out.println(
                "Performance: "
                        + result.getPerformance()
        );
    }


    // =========================================================
    // PERFORMANCE
    // =========================================================

    private String getPerformance(
            double score) {

        if (score >= 8) {
            return "Excellent";
        }

        if (score >= 6) {
            return "Good";
        }

        if (score >= 4) {
            return "Average";
        }

        return "Needs Improvement";
    }


    // =========================================================
    // OVERALL FEEDBACK
    // =========================================================

    private String generateOverallFeedback(
            double score) {

        if (score >= 8) {

            return "Excellent technical performance. "
                    + "You have demonstrated strong technical knowledge. "
                    + "Continue practicing advanced concepts and "
                    + "real-world problem solving.";
        }

        if (score >= 6) {

            return "Good performance. "
                    + "Your technical fundamentals are good. "
                    + "Focus on improving explanations and "
                    + "strengthening advanced concepts.";
        }

        if (score >= 4) {

            return "Average performance. "
                    + "You understand some important concepts, "
                    + "but more practice is needed. "
                    + "Focus on fundamentals and practical problem solving.";
        }

        return "Needs improvement. "
                + "Focus on strengthening your technical fundamentals "
                + "and practice answering interview questions clearly.";
    }


    // =========================================================
    // GET INTERVIEW RESULT
    // =========================================================

    public InterviewResult getResult(
            Long userId) {

        Optional<InterviewResult> result =
                resultRepository
                        .findByUserId(userId);

        return result.orElseGet(
                InterviewResult::new
        );
    }


    // =========================================================
    // EVALUATION RESPONSE
    // =========================================================

    public static class EvaluationResponse {

        private Integer score;

        private String feedback;


        public Integer getScore() {
            return score;
        }


        public void setScore(
                Integer score) {

            this.score = score;
        }


        public String getFeedback() {
            return feedback;
        }


        public void setFeedback(
                String feedback) {

            this.feedback = feedback;
        }
    }
}