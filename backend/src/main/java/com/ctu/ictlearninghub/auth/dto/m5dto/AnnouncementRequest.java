package com.ctu.ictlearninghub.auth.dto.m5dto;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public class AnnouncementRequest {
    private String title;
    private String content;
    private YearLevel targetYearLevel;
    private Boolean pinned;
    private Boolean active;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public YearLevel getTargetYearLevel() {
        return targetYearLevel;
    }

    public void setTargetYearLevel(YearLevel targetYearLevel) {
        this.targetYearLevel = targetYearLevel;
    }

    public Boolean getPinned() {
        return pinned;
    }

    public void setPinned(Boolean pinned) {
        this.pinned = pinned;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
