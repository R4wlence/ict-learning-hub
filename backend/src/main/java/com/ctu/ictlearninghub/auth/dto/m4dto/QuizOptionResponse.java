package com.ctu.ictlearninghub.auth.dto.m4dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class QuizOptionResponse {
    private Long id;
    private String optionText;
    private Boolean correct;

    public QuizOptionResponse(Long id, String optionText, Boolean correct) {
        this.id = id;
        this.optionText = optionText;
        this.correct = correct;
    }

    public Long getId() {
        return id;
    }

    public String getOptionText() {
        return optionText;
    }

    public Boolean getCorrect() {
        return correct;
    }
}
