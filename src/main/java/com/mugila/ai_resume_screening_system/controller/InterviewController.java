package com.mugila.ai_resume_screening_system.controller;

import com.mugila.ai_resume_screening_system.dto.InterviewAnswerRequest;
import com.mugila.ai_resume_screening_system.dto.InterviewRequest;
import com.mugila.ai_resume_screening_system.entity.User;
import com.mugila.ai_resume_screening_system.model.InterviewAnswer;
import com.mugila.ai_resume_screening_system.model.InterviewQuestion;
import com.mugila.ai_resume_screening_system.model.InterviewResult;
import com.mugila.ai_resume_screening_system.model.Resume;
import com.mugila.ai_resume_screening_system.security.CurrentUser;
import com.mugila.ai_resume_screening_system.service.InterviewService;
import com.mugila.ai_resume_screening_system.service.ResumeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/*
 * The user is ALWAYS the logged-in user (from the JWT).
 * A "userId" sent in the request body / URL is only accepted when it
 * equals the caller's own id (HR / ADMIN may read any).
 */
@RestController
@RequestMapping("/interview")
@CrossOrigin(origins = "*")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private ResumeService resumeService;

    @Autowired
    private CurrentUser currentUser;


    // =====================================================
    // GENERATE QUESTIONS
    // =====================================================

    @PostMapping("/questions")
    public List<InterviewQuestion> generateQuestions(
            @RequestBody InterviewRequest request,
            Authentication authentication) {

        User user = currentUser.user(authentication);

        if (request.getSkills() == null
                || request.getSkills().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please enter your skills");
        }

        if (request.getSkills().length() > 1000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Skills text is too long");
        }

        if (request.getResumeId() != null) {
            assertOwnsResume(request.getResumeId(), authentication);
        }

        return interviewService.generateQuestions(
                request.getSkills().trim(),
                request.getResumeId(),
                user.getId()
        );
    }

    @GetMapping("/questions/{resumeId}")
    public List<InterviewQuestion> getQuestions(
            @PathVariable Long resumeId,
            Authentication authentication) {

        assertOwnsResume(resumeId, authentication);

        return interviewService.getQuestions(resumeId);
    }


    // =====================================================
    // EVALUATE ANSWER
    // =====================================================

    @PostMapping("/evaluate")
    public Object evaluateAnswer(
            @RequestBody InterviewAnswerRequest request,
            Authentication authentication) {

        User user = currentUser.user(authentication);

        if (request.getAnswer() == null
                || request.getAnswer().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Please write an answer first");
        }

        if (request.getAnswer().length() > 2000) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Answer is too long (maximum 2000 characters)");
        }

        return interviewService.evaluateAnswer(
                request.getQuestionId(),
                user.getId(),
                request.getQuestion(),
                request.getAnswer()
        );
    }


    // =====================================================
    // HISTORY / RESULT
    // =====================================================

    @GetMapping("/answers/{userId}")
    public List<InterviewAnswer> getUserAnswers(
            @PathVariable Long userId,
            Authentication authentication) {

        assertSelfOrRecruiter(userId, authentication);

        return interviewService.getUserAnswers(userId);
    }

    @GetMapping("/result/{userId}")
    public InterviewResult getResult(
            @PathVariable Long userId,
            Authentication authentication) {

        assertSelfOrRecruiter(userId, authentication);

        return interviewService.getResult(userId);
    }


    // =====================================================
    // HELPERS
    // =====================================================

    private void assertSelfOrRecruiter(
            Long userId,
            Authentication authentication) {

        User user = currentUser.user(authentication);

        boolean self = user.getId() != null
                && user.getId().equals(userId);

        if (!self && !currentUser.isHrOrAdmin(authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view your own interview data.");
        }
    }

    private void assertOwnsResume(
            Long resumeId,
            Authentication authentication) {

        Resume resume = resumeService.getResumeById(resumeId);

        if (resume == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not found");
        }

        String email = currentUser.email(authentication);

        boolean owner = resume.getOwnerEmail() != null
                && resume.getOwnerEmail().equalsIgnoreCase(email);

        if (!owner && !currentUser.isHrOrAdmin(authentication)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this resume.");
        }
    }
}
