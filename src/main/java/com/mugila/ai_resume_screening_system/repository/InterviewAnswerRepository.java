package com.mugila.ai_resume_screening_system.repository;

import com.mugila.ai_resume_screening_system.model.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewAnswerRepository
        extends JpaRepository<InterviewAnswer, Long> {


    List<InterviewAnswer> findByUserId(Long userId);


    List<InterviewAnswer> findByQuestionId(Long questionId);

}