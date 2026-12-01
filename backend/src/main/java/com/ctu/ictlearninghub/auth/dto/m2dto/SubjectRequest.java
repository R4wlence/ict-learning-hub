package com.ctu.ictlearninghub.auth.dto.m2dto;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public class SubjectRequest {
    private String code;
    private String title;
    private String description;
    private YearLevel yearLevel;

    public SubjectRequest(){}

    public SubjectRequest(String code,
                          String description,
                          String title,
                          YearLevel yearLevel) {
        this.code = code;
        this.description = description;
        this.title = title;
        this.yearLevel = yearLevel;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public YearLevel getYearLevel() {
        return yearLevel;
    }

    public void setYearLevel(YearLevel yearLevel) {
        this.yearLevel = yearLevel;
    }
}
