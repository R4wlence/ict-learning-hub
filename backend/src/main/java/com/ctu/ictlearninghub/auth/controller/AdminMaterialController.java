package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialResponse;
import com.ctu.ictlearninghub.auth.service.authservice.LearningMaterialService;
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
@RequestMapping("/api/admin/materials")
@PreAuthorize("hasRole('ADMIN')")
public class AdminMaterialController {
    private final LearningMaterialService learningMaterialService;

    public AdminMaterialController(LearningMaterialService learningMaterialService) {
        this.learningMaterialService = learningMaterialService;
    }

    @GetMapping("/pending")
    public List<MaterialResponse> getPendingMaterials() {
        return learningMaterialService.getPendingMaterials();
    }

    @PatchMapping("/{materialId}/approve")
    public MaterialResponse approveMaterial(@PathVariable Long materialId) {
        return learningMaterialService.approveMaterial(materialId);
    }

    @DeleteMapping("/{materialId}/pending")
    public ResponseEntity<Void> rejectPendingMaterial(@PathVariable Long materialId) {
        learningMaterialService.rejectPendingMaterial(materialId);
        return ResponseEntity.noContent().build();
    }
}
