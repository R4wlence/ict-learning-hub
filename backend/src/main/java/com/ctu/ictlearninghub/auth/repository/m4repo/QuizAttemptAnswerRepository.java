package com.ctu.ictlearninghub.auth.repository.m4repo;

import com.ctu.ictlearninghub.auth.entity.m4entity.QuizAttemptAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAttemptAnswerRepository extends JpaRepository<QuizAttemptAnswer, Long> {
    List<QuizAttemptAnswer> findByAttempt_IdOrderByIdAsc(long attemptId);
}
