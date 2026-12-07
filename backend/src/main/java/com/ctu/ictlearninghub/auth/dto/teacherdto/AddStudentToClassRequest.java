package com.ctu.ictlearninghub.auth.dto.teacherdto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddStudentToClassRequest(@NotBlank @Size(max = 50) String studentId) {
}
