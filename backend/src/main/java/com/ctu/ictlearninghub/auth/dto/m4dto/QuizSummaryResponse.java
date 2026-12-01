package com.ctu.ictlearninghub.auth.dto.m4dto;

public class QuizSummaryResponse {
    private Long id;
    private Long subjectId;
    private String subjectTitle;
    private Long learningMaterialId;
    private String title;
    private String description;
    private Integer questionCount;
    private Integer passingPercentage;

    public QuizSummaryResponse(
            Long id,
            Long subjectId,
            String subjectTitle,
            Long learningMaterialId,
            String title,
            String description,
            Integer questionCount,
            Integer passingPercentage) {
        this.id = id;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.learningMaterialId = learningMaterialId;
        this.title = title;
        this.description = description;
        this.questionCount = questionCount;
        this.passingPercentage = passingPercentage;
    }

    public Long getId() {
        return id;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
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

    public Integer getQuestionCount() {
        return questionCount;
    }

    public Integer getPassingPercentage() {
        return passingPercentage;
    }
}
