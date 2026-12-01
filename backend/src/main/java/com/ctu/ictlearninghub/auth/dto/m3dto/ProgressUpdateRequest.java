package com.ctu.ictlearninghub.auth.dto.m3dto;

public class ProgressUpdateRequest {
    private Integer lastPosition;

    public ProgressUpdateRequest(){}
    public ProgressUpdateRequest(Integer lastPosition){
        this.lastPosition = lastPosition;
    }
    public Integer getLastPosition(){
        return lastPosition;
    }

    public void setLastPosition(Integer lastPosition){
        this.lastPosition = lastPosition;
    }
}
