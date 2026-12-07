package com.ctu.ictlearninghub.auth.service.authservice;

import com.ctu.ictlearninghub.auth.dto.authdto.AuthResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.ForgotPasswordRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.LoginRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.MessageResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.ResetPasswordRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.StudentVerificationResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.UserResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.TeacherRegisterRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.TeacherVerificationResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AuthService {
    public RegisterResponse register(RegisterRequest req);

    public RegisterResponse registerTeacher(TeacherRegisterRequest req);

    public MessageResponse verifyAccount(String token);

    public AuthResponse login(LoginRequest req);

    public AuthResponse loginTeacher(LoginRequest req);

    public MessageResponse logout(String bearerToken);

    public MessageResponse forgotPassword(ForgotPasswordRequest req);

    public MessageResponse resetPassword(ResetPasswordRequest req);

    List<StudentVerificationResponse> getPendingStudents();

    List<TeacherVerificationResponse> getPendingTeachers();

    List<StudentVerificationResponse> searchStudents(String query);

    StudentVerificationResponse verifyStudentByAdmin(long studentId);

    TeacherVerificationResponse verifyTeacherByAdmin(long teacherId);

    void removePendingStudent(long studentId);

    void removePendingTeacher(long teacherId);

    UserResponse updateProfilePicture(long userId, MultipartFile file);

    UserResponse updateProfilePicture(long userId, String profilePictureUrl);
}
