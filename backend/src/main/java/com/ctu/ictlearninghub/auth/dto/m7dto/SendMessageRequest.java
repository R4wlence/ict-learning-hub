package com.ctu.ictlearninghub.auth.dto.m7dto;

public class SendMessageRequest {
    private Long studentId;
    private String content;

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
