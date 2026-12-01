package com.ctu.ictlearninghub.auth.repository.m4repo;

import com.ctu.ictlearninghub.auth.entity.m4entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findByQuiz_IdAndActiveTrueOrderByOrderIndexAsc(long quizId);
}
