package com.ctu.ictlearninghub.auth.dto.authdto;

import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public record UserResponse(Long userId, String fullName, String studentId, String email,
                           YearLevel yearLevel, Role role) {
}
