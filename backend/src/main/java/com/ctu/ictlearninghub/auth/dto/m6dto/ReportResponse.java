package com.ctu.ictlearninghub.auth.dto.m6dto;

import com.ctu.ictlearninghub.auth.entity.enums.ReportStatus;

import java.time.LocalDateTime;

public class ReportResponse {
    private final Long id;
    private final Long sharedNoteId;
    private final String sharedNoteTitle;
    private final Long reporterId;
    private final String reporterName;
    private final String reason;
    private final ReportStatus status;
    private final String moderatorNotes;
    private final Long reviewedById;
    private final String reviewedByName;
    private final LocalDateTime createdAt;
    private final LocalDateTime reviewedAt;

    public ReportResponse(Long id, Long sharedNoteId, String sharedNoteTitle, Long reporterId,
                          String reporterName, String reason, ReportStatus status, String moderatorNotes,
                          Long reviewedById, String reviewedByName, LocalDateTime createdAt,
                          LocalDateTime reviewedAt) {
        this.id = id;
        this.sharedNoteId = sharedNoteId;
        this.sharedNoteTitle = sharedNoteTitle;
        this.reporterId = reporterId;
        this.reporterName = reporterName;
        this.reason = reason;
        this.status = status;
        this.moderatorNotes = moderatorNotes;
        this.reviewedById = reviewedById;
        this.reviewedByName = reviewedByName;
        this.createdAt = createdAt;
        this.reviewedAt = reviewedAt;
    }

    public Long getId() { return id; }
    public Long getSharedNoteId() { return sharedNoteId; }
    public String getSharedNoteTitle() { return sharedNoteTitle; }
    public Long getReporterId() { return reporterId; }
    public String getReporterName() { return reporterName; }
    public String getReason() { return reason; }
    public ReportStatus getStatus() { return status; }
    public String getModeratorNotes() { return moderatorNotes; }
    public Long getReviewedById() { return reviewedById; }
    public String getReviewedByName() { return reviewedByName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
}
