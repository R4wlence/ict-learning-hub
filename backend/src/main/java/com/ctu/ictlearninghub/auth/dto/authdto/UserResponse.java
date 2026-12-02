package com.ctu.ictlearninghub.auth.dto.authdto;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public record UserResponse(
        Long id,
        String fullName,
        String studentId,
        String email,
        String role,
        String yearLevel,
        boolean verified,
        String profilePictureUrl
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getStudentId(),
                user.getEmail(),
                user.getRole().name(),
                user.getYearLevel() != null ? user.getYearLevel().name() : null,
                user.isVerified(),
                user.getProfilePictureUrl()
        );
    }
}
