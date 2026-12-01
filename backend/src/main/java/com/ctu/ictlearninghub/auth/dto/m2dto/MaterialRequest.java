package com.ctu.ictlearninghub.auth.dto.m2dto;

public class MaterialRequest {
    private Long subjectId;
    private String title;
    private String contentBody;
    private String fileUrl;
    private boolean allowDownload;
    private Integer orderIndex;

    public MaterialRequest(){}

    public MaterialRequest(boolean allowDownload,
                           String contentBody,
                           String fileUrl,
                           Integer orderIndex,
                           Long subjectId,
                           String title) {
        this.allowDownload = allowDownload;
        this.contentBody = contentBody;
        this.fileUrl = fileUrl;
        this.orderIndex = orderIndex;
        this.subjectId = subjectId;
        this.title = title;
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

    public Integer getOrderIndex() {
        return orderIndex;
    }

    public void setOrderIndex(Integer orderIndex) {
        this.orderIndex = orderIndex;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
