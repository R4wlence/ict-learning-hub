package com.ctu.ictlearninghub.auth.dto.authdto;

public record TeacherVerificationResponse(Long userId, String fullName, String email, boolean verified) {
}
