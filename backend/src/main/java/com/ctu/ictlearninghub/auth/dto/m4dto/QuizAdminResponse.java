package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.time.LocalDateTime;
import java.util.List;

public class QuizAdminResponse {
    private Long id;
    private Long subjectId;
    private Long learningMaterialId;
    private String title;
    private String description;
    private Integer passingPercentage;
    private boolean published;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<QuizQuestionResponse> questions;

    public QuizAdminResponse(
            Long id,
            Long subjectId,
            Long learningMaterialId,
            String title,
            String description,
            Integer passingPercentage,
            boolean published,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            List<QuizQuestionResponse> questions) {
        this.id = id;
        this.subjectId = subjectId;
        this.learningMaterialId = learningMaterialId;
        this.title = title;
        this.description = description;
        this.passingPercentage = passingPercentage;
        this.published = published;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.questions = questions;
    }

    public Long getId() {
        return id;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public Long getLearningMaterialId() {
        return learningMaterialId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getPassingPercentage() {
        return passingPercentage;
    }

    public boolean isPublished() {
        return published;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<QuizQuestionResponse> getQuestions() {
        return questions;
    }
}
