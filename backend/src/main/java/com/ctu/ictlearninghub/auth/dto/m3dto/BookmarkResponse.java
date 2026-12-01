package com.ctu.ictlearninghub.auth.dto.m3dto;

import java.time.LocalDateTime;

public class BookmarkResponse {
    private Long id;
    private Long materialId;
    private String materialTitle;
    private Long subjectId;
    private String subjectTitle;
    private LocalDateTime createAt;

    public BookmarkResponse(){}

    public BookmarkResponse(LocalDateTime createAt,
                            Long id,
                            String materialTitle,
                            Long materialId,
                            Long subjectId,
                            String subjectTitle) {
        this.createAt = createAt;
        this.id = id;
        this.materialTitle = materialTitle;
        this.materialId = materialId;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public void setCreateAt(LocalDateTime createAt) {
        this.createAt = createAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMaterialTitle() {
        return materialTitle;
    }

    public void setMaterialTitle(String materialTitle) {
        this.materialTitle = materialTitle;
    }

    public Long getMaterialId() {
        return materialId;
    }

    public void setMaterialId(Long materialId) {
        this.materialId = materialId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }
}
