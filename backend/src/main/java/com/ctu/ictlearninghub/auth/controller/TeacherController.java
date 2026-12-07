package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialRequest;
import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialResponse;
import com.ctu.ictlearninghub.auth.dto.teacherdto.AddStudentToClassRequest;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherClassRequest;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherClassResponse;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherStudentProgressResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.authservice.LearningMaterialService;
import com.ctu.ictlearninghub.auth.service.teacherservice.TeacherService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('TEACHER')")
public class TeacherController {
    private final TeacherService teacherService;
    private final LearningMaterialService learningMaterialService;

    public TeacherController(TeacherService teacherService, LearningMaterialService learningMaterialService) {
        this.teacherService = teacherService;
        this.learningMaterialService = learningMaterialService;
    }

    @PostMapping("/classes")
    public ResponseEntity<TeacherClassResponse> createClass(
            @Valid @RequestBody TeacherClassRequest request,
            @AuthenticationPrincipal User teacher) {
        return ResponseEntity.status(HttpStatus.CREATED).body(teacherService.createClass(request, teacher));
    }

    @GetMapping("/classes")
    public List<TeacherClassResponse> getClasses(@AuthenticationPrincipal User teacher) {
        return teacherService.getClasses(teacher);
    }

    @PostMapping("/classes/{classId}/students")
    public TeacherClassResponse addStudent(
            @PathVariable Long classId,
            @Valid @RequestBody AddStudentToClassRequest request,
            @AuthenticationPrincipal User teacher) {
        return teacherService.addStudent(classId, request.studentId(), teacher);
    }

    @DeleteMapping("/classes/{classId}/students/{studentId}")
    public TeacherClassResponse removeStudent(
            @PathVariable Long classId,
            @PathVariable String studentId,
            @AuthenticationPrincipal User teacher) {
        return teacherService.removeStudent(classId, studentId, teacher);
    }

    @GetMapping("/classes/{classId}/students/{studentId}/progress")
    public TeacherStudentProgressResponse getStudentProgress(
            @PathVariable Long classId,
            @PathVariable String studentId,
            @AuthenticationPrincipal User teacher) {
        return teacherService.getStudentProgress(classId, studentId, teacher);
    }

    @PostMapping("/materials")
    public ResponseEntity<MaterialResponse> submitMaterial(@RequestBody MaterialRequest request,
                                                           @AuthenticationPrincipal User teacher) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(learningMaterialService.submitMaterial(request, teacher));
    }

    @GetMapping("/materials")
    public List<MaterialResponse> getSubmittedMaterials(@AuthenticationPrincipal User teacher) {
        return learningMaterialService.getSubmittedMaterials(teacher);
    }
}
