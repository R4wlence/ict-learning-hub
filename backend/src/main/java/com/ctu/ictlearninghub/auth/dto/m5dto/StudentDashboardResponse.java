package com.ctu.ictlearninghub.auth.dto.m5dto;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

import java.util.List;

public class StudentDashboardResponse {
    private Long userId;
    private String fullName;
    private YearLevel yearLevel;
    private long accessibleSubjectCount;
    private long accessibleMaterialCount;
    private long completedMaterialCount;
    private long quizAttemptCount;
    private List<AnnouncementResponse> announcements;

    public StudentDashboardResponse(
            Long userId,
            String fullName,
            YearLevel yearLevel,
            long accessibleSubjectCount,
            long accessibleMaterialCount,
            long completedMaterialCount,
            long quizAttemptCount,
            List<AnnouncementResponse> announcements) {
        this.userId = userId;
        this.fullName = fullName;
        this.yearLevel = yearLevel;
        this.accessibleSubjectCount = accessibleSubjectCount;
        this.accessibleMaterialCount = accessibleMaterialCount;
        this.completedMaterialCount = completedMaterialCount;
        this.quizAttemptCount = quizAttemptCount;
        this.announcements = announcements;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public YearLevel getYearLevel() {
        return yearLevel;
    }

    public long getAccessibleSubjectCount() {
        return accessibleSubjectCount;
    }

    public long getAccessibleMaterialCount() {
        return accessibleMaterialCount;
    }

    public long getCompletedMaterialCount() {
        return completedMaterialCount;
    }

    public long getQuizAttemptCount() {
        return quizAttemptCount;
    }

    public List<AnnouncementResponse> getAnnouncements() {
        return announcements;
    }
}
