package com.ctu.ictlearninghub.auth.dto.teacherdto;

import java.time.LocalDateTime;
import java.util.List;

public record TeacherClassResponse(
        Long id,
        String name,
        String description,
        LocalDateTime createdAt,
        List<TeacherStudentResponse> students) {
}
