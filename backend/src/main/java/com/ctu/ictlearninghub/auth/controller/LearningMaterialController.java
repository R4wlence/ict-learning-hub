package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialRequest;
import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.authservice.LearningMaterialService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/material")
public class LearningMaterialController {
    private final LearningMaterialService learningMaterialService;

    public LearningMaterialController(LearningMaterialService learningMaterialService) {
        this.learningMaterialService = learningMaterialService;
    }

    @GetMapping("/subject/{subjectId}")
    public List<MaterialResponse> getMaterialsBySubject(
            @PathVariable Long subjectId,
            @AuthenticationPrincipal User currentUser) {
        return learningMaterialService.getMaterialsBySubject(subjectId, currentUser);
    }

    @GetMapping("/{id}")
    public MaterialResponse getMaterialById(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        return learningMaterialService.getMaterialById(id, currentUser);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadMaterial(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        Resource resource = learningMaterialService.getDownloadableFile(id, currentUser);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment")
                .body(resource);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MaterialResponse> createMaterial(
            @RequestBody MaterialRequest request) {
        MaterialResponse response = learningMaterialService.createMaterial(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public MaterialResponse updateMaterial(
            @PathVariable Long id,
            @RequestBody MaterialRequest request) {
        return learningMaterialService.updateMaterial(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMaterial(@PathVariable Long id) {
        learningMaterialService.deleteMaterial(id);
        return ResponseEntity.noContent().build();
    }
}
