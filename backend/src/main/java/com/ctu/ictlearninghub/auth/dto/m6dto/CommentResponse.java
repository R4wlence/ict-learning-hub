package com.ctu.ictlearninghub.auth.dto.m6dto;

import java.time.LocalDateTime;

public class CommentResponse {
    private final Long id;
    private final Long sharedNoteId;
    private final Long authorId;
    private final String authorName;
    private final String content;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public CommentResponse(Long id, Long sharedNoteId, Long authorId, String authorName,
                           String content, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.sharedNoteId = sharedNoteId;
        this.authorId = authorId;
        this.authorName = authorName;
        this.content = content;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() { return id; }
    public Long getSharedNoteId() { return sharedNoteId; }
    public Long getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }
    public String getContent() { return content; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
