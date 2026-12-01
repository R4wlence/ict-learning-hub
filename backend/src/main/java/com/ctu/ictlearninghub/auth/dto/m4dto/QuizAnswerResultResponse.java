package com.ctu.ictlearninghub.auth.dto.m4dto;

public class QuizAnswerResultResponse {
    private Long questionId;
    private String questionText;
    private String selectedOptionText;
    private String correctOptionText;
    private String explanation;
    private Integer pointsEarned;
    private boolean correct;

    public QuizAnswerResultResponse(
            Long questionId,
            String questionText,
            String selectedOptionText,
            String correctOptionText,
            String explanation,
            Integer pointsEarned,
            boolean correct) {
        this.questionId = questionId;
        this.questionText = questionText;
        this.selectedOptionText = selectedOptionText;
        this.correctOptionText = correctOptionText;
        this.explanation = explanation;
        this.pointsEarned = pointsEarned;
        this.correct = correct;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public String getSelectedOptionText() {
        return selectedOptionText;
    }

    public String getCorrectOptionText() {
        return correctOptionText;
    }

    public String getExplanation() {
        return explanation;
    }

    public Integer getPointsEarned() {
        return pointsEarned;
    }

    public boolean isCorrect() {
        return correct;
    }
}
