package com.ctu.ictlearninghub.auth.repository.m4repo;

import com.ctu.ictlearninghub.auth.entity.m4entity.QuizAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUser_IdAndQuiz_IdOrderByAttemptNumberDesc(long userId, long quizId);
    List<QuizAttempt> findByUser_IdOrderBySubmittedAtDesc(long userId);
    int countByUser_IdAndQuiz_Id(long userId, long quizId);
    int countByQuiz_Id(long quizId);
    long countByUser_Id(long userId);
}
