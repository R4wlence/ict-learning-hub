package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.authdto.AuthResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.ForgotPasswordRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.LoginRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.MessageResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.ResetPasswordRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.UpdateProfilePictureRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.UserResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.TeacherRegisterRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.authservice.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/teacher/register")
    public ResponseEntity<RegisterResponse> registerTeacher(@Valid @RequestBody TeacherRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerTeacher(request));
    }

    @GetMapping("/verify")
    public MessageResponse verifyAccount(@RequestParam String token) {
        return authService.verifyAccount(token);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/teacher/login")
    public AuthResponse loginTeacher(@Valid @RequestBody LoginRequest request) {
        return authService.loginTeacher(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A bearer token is required");
        }
        return authService.logout(authorization.substring(7).trim());
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return authService.forgotPassword(request);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return authService.resetPassword(request);
    }

    @GetMapping("/me")
    public UserResponse currentUser(@AuthenticationPrincipal User user) {
        return UserResponse.from(user);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @PatchMapping(value = "/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public UserResponse updateProfilePicture(
            @AuthenticationPrincipal User user,
            @RequestParam("file") MultipartFile file) {
        return authService.updateProfilePicture(user.getId(), file);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'STUDENT')")
    @PatchMapping(value = "/profile-picture", consumes = MediaType.APPLICATION_JSON_VALUE)
    public UserResponse updateProfilePictureUrl(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateProfilePictureRequest request) {
        return authService.updateProfilePicture(user.getId(), request.profilePictureUrl());
    }
}
