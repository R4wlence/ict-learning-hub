package com.ctu.ictlearninghub.auth.dto.authdto;

import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public record StudentVerificationResponse(Long userId, String fullName, String studentId,
                                          String email, YearLevel yearLevel, boolean verified) {
}
