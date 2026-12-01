package com.ctu.ictlearninghub.auth.dto.m2dto;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public class SubjectResponse {
    private Long id;
    private String code;
    private String title;
    private String description;
    private YearLevel yearLevel;
    private long materialCount;

    private SubjectResponse(){}

    public SubjectResponse(Long id,
                           String code,
                           String description,
                           long materialCount,
                           String title,
                           YearLevel yearLevel) {
        this.id = id;
        this.code = code;
        this.description = description;
        this.materialCount = materialCount;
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public long getMaterialCount() {
        return materialCount;
    }

    public void setMaterialCount(long materialCount) {
        this.materialCount = materialCount;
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
