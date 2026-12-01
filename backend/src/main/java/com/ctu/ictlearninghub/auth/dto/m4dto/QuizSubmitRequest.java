package com.ctu.ictlearninghub.auth.dto.m4dto;

import java.util.List;

public class QuizSubmitRequest {
    private List<QuizSubmitAnswerRequest> answers;

    public List<QuizSubmitAnswerRequest> getAnswers() {
        return answers;
    }

    public void setAnswers(List<QuizSubmitAnswerRequest> answers) {
        this.answers = answers;
    }
}
