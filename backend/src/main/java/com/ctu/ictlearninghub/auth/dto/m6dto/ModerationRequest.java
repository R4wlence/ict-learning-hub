package com.ctu.ictlearninghub.auth.dto.m6dto;

import com.ctu.ictlearninghub.auth.entity.enums.ReportStatus;

public class ModerationRequest {
    private ReportStatus status;
    private String moderatorNotes;

    public ReportStatus getStatus() { return status; }
    public void setStatus(ReportStatus status) { this.status = status; }
    public String getModeratorNotes() { return moderatorNotes; }
    public void setModeratorNotes(String moderatorNotes) { this.moderatorNotes = moderatorNotes; }
}
