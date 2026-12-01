package com.ctu.ictlearninghub.auth.dto.m7dto;

import java.time.LocalDateTime;

public class MessageResponse {
    private final Long id;
    private final Long senderId;
    private final String senderName;
    private final Long recipientId;
    private final String recipientName;
    private final String content;
    private final boolean read;
    private final LocalDateTime sentAt;

    public MessageResponse(Long id, Long senderId, String senderName, Long recipientId,
                           String recipientName, String content, boolean read, LocalDateTime sentAt) {
        this.id = id;
        this.senderId = senderId;
        this.senderName = senderName;
        this.recipientId = recipientId;
        this.recipientName = recipientName;
        this.content = content;
        this.read = read;
        this.sentAt = sentAt;
    }

    public Long getId() { return id; }
    public Long getSenderId() { return senderId; }
    public String getSenderName() { return senderName; }
    public Long getRecipientId() { return recipientId; }
    public String getRecipientName() { return recipientName; }
    public String getContent() { return content; }
    public boolean isRead() { return read; }
    public LocalDateTime getSentAt() { return sentAt; }
}
