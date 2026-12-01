package com.ctu.ictlearninghub.auth.repository.m4repo;

import com.ctu.ictlearninghub.auth.entity.m4entity.QuizOption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizOptionRepository extends JpaRepository<QuizOption, Long> {
    List<QuizOption> findByQuestion_IdAndActiveTrueOrderByIdAsc(long questionId);
}
