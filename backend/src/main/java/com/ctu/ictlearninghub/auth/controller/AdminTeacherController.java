package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.authdto.TeacherVerificationResponse;
import com.ctu.ictlearninghub.auth.service.authservice.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/teachers")
public class AdminTeacherController {
    private final AuthService authService;

    public AdminTeacherController(AuthService authService) {
        this.authService = authService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public List<TeacherVerificationResponse> getPendingTeachers() {
        return authService.getPendingTeachers();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{teacherId}/verify")
    public TeacherVerificationResponse verifyTeacher(@PathVariable long teacherId) {
        return authService.verifyTeacherByAdmin(teacherId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{teacherId}")
    public ResponseEntity<Void> removePendingTeacher(@PathVariable long teacherId) {
        authService.removePendingTeacher(teacherId);
        return ResponseEntity.noContent().build();
    }
}
