package com.ctu.ictlearninghub.auth.dto.authdto;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

public class RegisterResponse {
    private Long userId;
    private String fullName;
    private String studentId;
    private String email;
    private YearLevel yearLevel;
    private boolean isVerified;
    private String message;

    public RegisterResponse(User user,
                            String message) {
        this.email = user.getEmail();
        this.fullName = user.getFullName();
        this.isVerified = user.isVerified();
        this.message = message;
        this.studentId = user.getStudentId();
        this.userId = user.getId();
        this.yearLevel = user.getYearLevel();
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getStudentId() {
        return studentId;
    }

    public String getEmail() {
        return email;
    }

    public YearLevel getYearLevel() {
        return yearLevel;
    }

    public boolean isVerified() {
        return isVerified;
    }

    public String getMessage() {
        return message;
    }
}
