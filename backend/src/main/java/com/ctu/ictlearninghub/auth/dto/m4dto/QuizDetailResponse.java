package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.util.List;

public class QuizDetailResponse {
    private Long id;
    private Long subjectId;
    private Long learningMaterialId;
    private String title;
    private String description;
    private Integer passingPercentage;
    private List<QuizQuestionResponse> questions;

    public QuizDetailResponse(
            Long id,
            Long subjectId,
            Long learningMaterialId,
            String title,
            String description,
            Integer passingPercentage,
            List<QuizQuestionResponse> questions) {
        this.id = id;
        this.subjectId = subjectId;
        this.learningMaterialId = learningMaterialId;
        this.title = title;
        this.description = description;
        this.passingPercentage = passingPercentage;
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

    public List<QuizQuestionResponse> getQuestions() {
        return questions;
    }
}
