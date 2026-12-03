package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewQuestionRepository
        extends JpaRepository<InterviewQuestion, Long> {


    List<InterviewQuestion> findByResumeId(Long resumeId);

}