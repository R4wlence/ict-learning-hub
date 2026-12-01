package com.ctu.ictlearninghub.auth.dto.m3dto;


import java.time.LocalDateTime;

public class ProgressResponse {
    private Long id;
    private Long materialId;
    private String materialTitle;
    private Long subjectId;
    private Integer lastPosition;
    private boolean completed = false;
    private LocalDateTime lastAccessedAt;
    private LocalDateTime completedAt;

    public ProgressResponse(){}

    public ProgressResponse(boolean completed,
                            LocalDateTime completedAt,
                            Long id,
                            LocalDateTime lastAccessedAt,
                            Integer lastPosition,
                            Long materialId,
                            String materialTitle,
                            Long subjectId) {
        this.completed = completed;
        this.completedAt = completedAt;
        this.id = id;
        this.lastAccessedAt = lastAccessedAt;
        this.lastPosition = lastPosition;
        this.materialId = materialId;
        this.materialTitle = materialTitle;
        this.subjectId = subjectId;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }

    public void setLastAccessedAt(LocalDateTime lastAccessedAt) {
        this.lastAccessedAt = lastAccessedAt;
    }

    public Integer getLastPosition() {
        return lastPosition;
    }

    public void setLastPosition(Integer lastPosition) {
        this.lastPosition = lastPosition;
    }

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
    }

    public String getMaterialTitle() {
        return materialTitle;
    }

    public void setMaterialTitle(String materialTitle) {
        this.materialTitle = materialTitle;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }
}
