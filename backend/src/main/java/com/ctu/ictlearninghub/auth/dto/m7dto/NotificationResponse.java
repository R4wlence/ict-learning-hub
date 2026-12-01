package com.ctu.ictlearninghub.auth.dto.m7dto;

import com.ctu.ictlearninghub.auth.entity.enums.NotificationType;

import java.time.LocalDateTime;

public class NotificationResponse {
    private final Long id;
    private final NotificationType type;
    private final String title;
    private final String message;
    private final boolean read;
    private final LocalDateTime createdAt;

    public NotificationResponse(Long id, NotificationType type, String title,
                                String message, boolean read, LocalDateTime createdAt) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public NotificationType getType() { return type; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public boolean isRead() { return read; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
