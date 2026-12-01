package com.ctu.ictlearninghub.auth.dto.m6dto;

import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;

import java.time.LocalDateTime;
import java.util.Map;

public class SharedNoteResponse {
    private final Long id;
    private final String title;
    private final String content;
    private final Long subjectId;
    private final String subjectTitle;
    private final Long authorId;
    private final String authorName;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final long commentCount;
    private final Map<ReactionType, Long> reactions;
    private final boolean hidden;

    public SharedNoteResponse(Long id, String title, String content, Long subjectId,
                              String subjectTitle, Long authorId, String authorName,
                              LocalDateTime createdAt, LocalDateTime updatedAt,
                              long commentCount, Map<ReactionType, Long> reactions, boolean hidden) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.authorId = authorId;
        this.authorName = authorName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.commentCount = commentCount;
        this.reactions = Map.copyOf(reactions);
        this.hidden = hidden;
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public Long getSubjectId() { return subjectId; }
    public String getSubjectTitle() { return subjectTitle; }
    public Long getAuthorId() { return authorId; }
    public String getAuthorName() { return authorName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public long getCommentCount() { return commentCount; }
    public Map<ReactionType, Long> getReactions() { return reactions; }
    public boolean isHidden() { return hidden; }
}
