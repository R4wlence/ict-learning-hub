package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.util.List;

public class QuizRequest {
    private Long subjectId;
    private Long learningMaterialId;
    private String title;
    private String description;
    private Integer passingPercentage;
    private Boolean published;
    private List<QuizQuestionRequest> questions;

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Long getLearningMaterialId() {
        return learningMaterialId;
    }

    public void setLearningMaterialId(Long learningMaterialId) {
        this.learningMaterialId = learningMaterialId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPassingPercentage() {
        return passingPercentage;
    }

    public void setPassingPercentage(Integer passingPercentage) {
        this.passingPercentage = passingPercentage;
    }

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }

    public List<QuizQuestionRequest> getQuestions() {
        return questions;
    }

    public void setQuestions(List<QuizQuestionRequest> questions) {
        this.questions = questions;
    }
}
