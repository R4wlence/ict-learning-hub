package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.util.List;

public class QuizQuestionResponse {
    private Long id;
    private String questionText;
    private Integer orderIndex;
    private Integer points;
    private String explanation;
    private List<QuizOptionResponse> options;

    public QuizQuestionResponse(
            Long id,
            String questionText,
            Integer orderIndex,
            Integer points,
            String explanation,
            List<QuizOptionResponse> options) {
        this.id = id;
        this.questionText = questionText;
        this.orderIndex = orderIndex;
        this.points = points;
        this.explanation = explanation;
        this.options = options;
    }

    public Long getId() {
        return id;
    }

    public String getQuestionText() {
        return questionText;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public Integer getPoints() {
        return points;
    }

    public String getExplanation() {
        return explanation;
    }

    public List<QuizOptionResponse> getOptions() {
        return options;
    }
}
