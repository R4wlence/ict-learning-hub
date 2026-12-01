package com.ctu.ictlearninghub.auth.dto.m6dto;

import java.time.LocalDateTime;

public class PersonalNoteResponse {
    private final Long id;
    private final String title;
    private final String content;
    private final Long subjectId;
    private final String subjectTitle;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public PersonalNoteResponse(Long id, String title, String content, Long subjectId,
                                String subjectTitle, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Long getSubjectId() { return subjectId; }
    public String getSubjectTitle() { return subjectTitle; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
