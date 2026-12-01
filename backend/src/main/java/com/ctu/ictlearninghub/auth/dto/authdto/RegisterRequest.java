package com.ctu.ictlearninghub.auth.dto.authdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    @NotBlank
    @Size(max = 50)
    private String fullName;

    @NotBlank
    @Size(max = 50)
    private String studentId;

    @NotBlank
    @Email
    @Size(max = 50)
    private String email;

    @NotBlank
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters")
    private String password;

    @NotNull
    @Min(1)
    @Max(3)
    private Integer yearLevel;

    public RegisterRequest(){}

    public RegisterRequest(String email, String fullName, String password, String studentId, Integer yearLevel) {
        this.email = email;
        this.fullName = fullName;
        this.password = password;
        this.studentId = studentId;
        this.yearLevel = yearLevel;
    }

    public @NotBlank String getEmail() {
        return email;
    }

    public void setEmail(@NotBlank @Email String email) {
        this.email = email;
    }

    public @NotBlank String getFullName() {
        return fullName;
    }

    public void setFullName(@NotBlank String fullName) {
        this.fullName = fullName;
    }

    public @NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank @Size(min = 8, message = "Password must be at least 8 characters") String password) {
        this.password = password;
    }

    public @NotBlank String getStudentId() {
        return studentId;
    }

    public void setStudentId(@NotBlank String studentId) {
        this.studentId = studentId;
    }

    public @NotNull @Min(1) @Max(3) Integer getYearLevel() {
        return yearLevel;
    }

    public void setYearLevel(@NotNull @Min(1) @Max(3) Integer yearLevel) {
        this.yearLevel = yearLevel;
    }
}
