package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.time.LocalDateTime;

public class QuizAttemptSummaryResponse {
    private Long attemptId;
    private Integer attemptNumber;
    private Integer score;
    private Integer totalPoints;
    private Double percentage;
    private boolean passed;
    private LocalDateTime submittedAt;

    public QuizAttemptSummaryResponse(
            Long attemptId,
            Integer attemptNumber,
            Integer score,
            Integer totalPoints,
            Double percentage,
            boolean passed,
            LocalDateTime submittedAt) {
        this.attemptId = attemptId;
        this.attemptNumber = attemptNumber;
        this.score = score;
        this.totalPoints = totalPoints;
        this.percentage = percentage;
        this.passed = passed;
        this.submittedAt = submittedAt;
    }

    public Long getAttemptId() {
        return attemptId;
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
}
