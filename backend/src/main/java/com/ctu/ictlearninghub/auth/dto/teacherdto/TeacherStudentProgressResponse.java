package com.ctu.ictlearninghub.auth.dto.teacherdto;

import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressResponse;

import java.util.List;

public record TeacherStudentProgressResponse(
        String studentId,
        String fullName,
        List<ProgressResponse> progress) {
}
