package com.ctu.ictlearninghub.auth.dto.m5dto;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

import java.time.LocalDateTime;

public class AnnouncementResponse {
    private Long id;
    private String title;
    private String content;
    private YearLevel targetYearLevel;
    private boolean pinned;
    private boolean active;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AnnouncementResponse(
            Long id,
            String title,
            String content,
            YearLevel targetYearLevel,
            boolean pinned,
            boolean active,
            Long createdById,
            String createdByName,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.targetYearLevel = targetYearLevel;
        this.pinned = pinned;
        this.active = active;
        this.createdById = createdById;
        this.createdByName = createdByName;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public YearLevel getTargetYearLevel() {
        return targetYearLevel;
    }

    public boolean isPinned() {
        return pinned;
    }

    public boolean isActive() {
        return active;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public String getCreatedByName() {
        return createdByName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
