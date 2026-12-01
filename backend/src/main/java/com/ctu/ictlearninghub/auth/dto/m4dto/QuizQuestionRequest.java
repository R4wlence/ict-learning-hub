package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.util.List;

public class QuizQuestionRequest {
    private String questionText;
    private String explanation;
    private Integer orderIndex;
    private Integer points;
    private Boolean active;
    private List<QuizOptionRequest> options;

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public List<QuizOptionRequest> getOptions() {
        return options;
    }

    public void setOptions(List<QuizOptionRequest> options) {
        this.options = options;
    }
}
