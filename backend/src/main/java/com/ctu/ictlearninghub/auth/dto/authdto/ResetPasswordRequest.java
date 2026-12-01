package com.ctu.ictlearninghub.auth.dto.authdto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {
    @NotBlank
    private String resetToken;

    @NotBlank
    @Size(min = 8, max = 72)
    private String newPassword;

    public ResetPasswordRequest(){}

    public ResetPasswordRequest(String newPassword, String resetToken) {
        this.newPassword = newPassword;
        this.resetToken = resetToken;
    }

    public @NotBlank @Size(min = 8) String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(@NotBlank @Size(min = 8) String newPassword) {
        this.newPassword = newPassword;
    }

    public @NotBlank String getResetToken() {
        return resetToken;
    }

    public void setResetToken(@NotBlank String resetToken) {
        this.resetToken = resetToken;
    }
}
