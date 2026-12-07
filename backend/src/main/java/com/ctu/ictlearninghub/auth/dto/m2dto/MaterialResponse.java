package com.ctu.ictlearninghub.auth.dto.m2dto;

import java.time.LocalDateTime;

public class MaterialResponse {
    private Long id;
    private Long subjectId;
    private String title;
    private String contentBody;
    private String fileUrl;
    private boolean allowDownload;
    private Integer orderIndex;
    private LocalDateTime createdAt;
    private boolean approved;
    private Long submittedByUserId;
    private String submittedByName;

    public MaterialResponse(boolean allowDownload,
                            String contentBody,
                            LocalDateTime createdAt,
                            String fileUrl,
                            Long id,
                            Integer orderIndex,
                            Long subjectId,
                            String title,
                            boolean approved,
                            Long submittedByUserId,
                            String submittedByName) {
        this.allowDownload = allowDownload;
        this.contentBody = contentBody;
        this.createdAt = createdAt;
        this.fileUrl = fileUrl;
        this.id = id;
        this.orderIndex = orderIndex;
        this.subjectId = subjectId;
        this.title = title;
        this.approved = approved;
        this.submittedByUserId = submittedByUserId;
        this.submittedByName = submittedByName;
    }

    public boolean isAllowDownload() {
        return allowDownload;
    }

    public void setAllowDownload(boolean allowDownload) {
        this.allowDownload = allowDownload;
    }

    public String getContentBody() {
        return contentBody;
    }

    public void setContentBody(String contentBody) {
        this.contentBody = contentBody;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isApproved() {
        return approved;
    }

    public Long getSubmittedByUserId() {
        return submittedByUserId;
    }

    public String getSubmittedByName() {
        return submittedByName;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
