package com.ctu.ictlearninghub.auth.dto.authdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ForgotPasswordRequest {
    @NotBlank
    @Email
    @Size(max = 50)
    private String email;

    public ForgotPasswordRequest(){}

    public ForgotPasswordRequest(String email) {
        this.email = email;
    }

    public @NotBlank @Email String getEmail() {
        return email;
    }

    public void setEmail(@NotBlank @Email String email) {
        this.email = email;
    }
}
