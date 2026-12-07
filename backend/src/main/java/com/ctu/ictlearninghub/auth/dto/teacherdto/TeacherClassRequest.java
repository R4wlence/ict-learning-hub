package com.ctu.ictlearninghub.auth.dto.teacherdto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TeacherClassRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 2000) String description) {
}
