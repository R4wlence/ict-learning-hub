package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.time.LocalDateTime;
import java.util.List;

public class QuizResultResponse {
    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer attemptNumber;
    private Integer score;
    private Integer totalPoints;
    private Double percentage;
    private boolean passed;
    private LocalDateTime submittedAt;
    private List<QuizAnswerResultResponse> answers;

    public QuizResultResponse(
            Long attemptId,
            Long quizId,
            String quizTitle,
            Integer attemptNumber,
            Integer score,
            Integer totalPoints,
            Double percentage,
            boolean passed,
            LocalDateTime submittedAt,
            List<QuizAnswerResultResponse> answers) {
        this.attemptId = attemptId;
        this.quizId = quizId;
        this.quizTitle = quizTitle;
        this.attemptNumber = attemptNumber;
        this.score = score;
        this.totalPoints = totalPoints;
        this.percentage = percentage;
        this.passed = passed;
        this.submittedAt = submittedAt;
        this.answers = answers;
    }

    public Long getAttemptId() {
        return attemptId;
    }

    public Long getQuizId() {
        return quizId;
    }

    public String getQuizTitle() {
        return quizTitle;
    }

    public Integer getAttemptNumber() {
        return attemptNumber;
    }

    public Integer getScore() {
        return score;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public Double getPercentage() {
        return percentage;
    }

    public boolean isPassed() {
        return passed;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public List<QuizAnswerResultResponse> getAnswers() {
        return answers;
    }
}
