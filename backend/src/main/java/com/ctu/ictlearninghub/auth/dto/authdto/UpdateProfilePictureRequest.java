package com.ctu.ictlearninghub.auth.dto.authdto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfilePictureRequest(
        @NotBlank
        @Size(max = 2048)
        @Pattern(regexp = "(?i)^https?://\\S+$", message = "Profile picture URL must use HTTP or HTTPS")
        String profilePictureUrl
) {
}
