package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.authdto.StudentVerificationResponse;
import com.ctu.ictlearninghub.auth.service.authservice.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/students")
public class AdminStudentController {
    private final AuthService authService;

    public AdminStudentController(AuthService authService) {
        this.authService = authService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public List<StudentVerificationResponse> getPendingStudents() {
        return authService.getPendingStudents();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public List<StudentVerificationResponse> searchStudents(@RequestParam String query) {
        return authService.searchStudents(query);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{studentId}/verify")
    public StudentVerificationResponse verifyStudent(@PathVariable long studentId) {
        return authService.verifyStudentByAdmin(studentId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{studentId}")
    public ResponseEntity<Void> removePendingStudent(@PathVariable long studentId) {
        authService.removePendingStudent(studentId);
        return ResponseEntity.noContent().build();
    }
}
