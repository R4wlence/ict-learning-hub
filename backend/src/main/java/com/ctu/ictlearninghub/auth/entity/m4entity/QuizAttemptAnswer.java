package com.ctu.ictlearninghub.auth.entity.m4entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "quiz_attempt_answers")
public class QuizAttemptAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private QuizAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id")
    private QuizQuestion question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id")
    private QuizOption selectedOption;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String questionTextSnapshot;

    @Column(columnDefinition = "TEXT")
    private String selectedOptionTextSnapshot;

    @Column(columnDefinition = "TEXT")
    private String correctOptionTextSnapshot;

    @Column(columnDefinition = "TEXT")
    private String explanationSnapshot;

    @Column(nullable = false)
    private Integer pointsEarned = 0;

    @Column(nullable = false)
    private boolean correct;

    public QuizAttemptAnswer() {
    }

    public Long getId() {
        return id;
    }

    public QuizAttempt getAttempt() {
        return attempt;
    }

    public void setAttempt(QuizAttempt attempt) {
        this.attempt = attempt;
    }

    public QuizQuestion getQuestion() {
        return question;
    }

    public void setQuestion(QuizQuestion question) {
        this.question = question;
    }

    public QuizOption getSelectedOption() {
        return selectedOption;
    }

    public void setSelectedOption(QuizOption selectedOption) {
        this.selectedOption = selectedOption;
    }

    public String getQuestionTextSnapshot() {
        return questionTextSnapshot;
    }

    public void setQuestionTextSnapshot(String questionTextSnapshot) {
        this.questionTextSnapshot = questionTextSnapshot;
    }

    public String getSelectedOptionTextSnapshot() {
        return selectedOptionTextSnapshot;
    }

    public void setSelectedOptionTextSnapshot(String selectedOptionTextSnapshot) {
        this.selectedOptionTextSnapshot = selectedOptionTextSnapshot;
    }

    public String getCorrectOptionTextSnapshot() {
        return correctOptionTextSnapshot;
    }

    public void setCorrectOptionTextSnapshot(String correctOptionTextSnapshot) {
        this.correctOptionTextSnapshot = correctOptionTextSnapshot;
    }

    public String getExplanationSnapshot() {
        return explanationSnapshot;
    }

    public void setExplanationSnapshot(String explanationSnapshot) {
        this.explanationSnapshot = explanationSnapshot;
    }

    public Integer getPointsEarned() {
        return pointsEarned;
    }

    public void setPointsEarned(Integer pointsEarned) {
        this.pointsEarned = pointsEarned;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}
