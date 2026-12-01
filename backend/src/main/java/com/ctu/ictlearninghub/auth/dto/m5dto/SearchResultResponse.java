package com.ctu.ictlearninghub.auth.dto.m5dto;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public class SearchResultResponse {
    private String category;
    private Long id;
    private String title;
    private String description;
    private Long subjectId;
    private String subjectTitle;
    private YearLevel yearLevel;
    private boolean completed;

    public SearchResultResponse(
            String category,
            Long id,
            String title,
            String description,
            Long subjectId,
            String subjectTitle,
            YearLevel yearLevel,
            boolean completed) {
        this.category = category;
        this.id = id;
        this.title = title;
        this.description = description;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.yearLevel = yearLevel;
        this.completed = completed;
    }

    public String getCategory() {
        return category;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public YearLevel getYearLevel() {
        return yearLevel;
    }

    public boolean isCompleted() {
        return completed;
    }
}
