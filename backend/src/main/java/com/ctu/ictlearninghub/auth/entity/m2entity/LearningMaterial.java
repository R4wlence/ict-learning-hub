package com.ctu.ictlearninghub.auth.entity.m2entity;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "learning_materials")
public class LearningMaterial {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @Column(columnDefinition = "TEXT")
    private String contentBody;

    @Column(length = 100)
    private String title;

    @Column(length = 2048, nullable = false)
    private String fileUrl;

    @Column(nullable = false)
    private boolean allowDownload = false;

    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean approved = true;

    @Column(nullable = false)
    private Integer orderIndex;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    public LearningMaterial(){}

    public LearningMaterial(boolean allowDownload,
                            String contentBody,
                            LocalDateTime createdAt,
                            String fileUrl,
                            Integer orderIndex,
                            Subject subject,
                            LocalDateTime updatedAt) {
        this.allowDownload = allowDownload;
        this.contentBody = contentBody;
        this.createdAt = createdAt;
        this.fileUrl = fileUrl;
        this.orderIndex = orderIndex;
        this.subject = subject;
        this.updatedAt = updatedAt;
    }

    public LearningMaterial(boolean allowDownload,
                            String contentBody,
                            LocalDateTime createdAt,
                            String fileUrl,
                            Integer orderIndex,
                            Subject subject,
                            String title,
                            LocalDateTime updatedAt) {
        this.allowDownload = allowDownload;
        this.contentBody = contentBody;
        this.createdAt = createdAt;
        this.fileUrl = fileUrl;
        this.orderIndex = orderIndex;
        this.subject = subject;
        this.title = title;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public boolean isAllowDownload() {
        return allowDownload;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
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

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
