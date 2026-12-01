package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressResponse;
import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressUpdateRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.m3service.ProgressService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/material/{materialId}")
    public ProgressResponse getMaterialProgress(
            @PathVariable Long materialId,
            @AuthenticationPrincipal User currentUser) {
        return progressService.getMaterial(materialId, currentUser);
    }

    @PatchMapping("/material/{materialId}/position")
    public ProgressResponse updateReadingPosition(
            @PathVariable Long materialId,
            @RequestBody ProgressUpdateRequest request,
            @AuthenticationPrincipal User currentUser) {
        return progressService.updateReadingPosition(materialId, request, currentUser);
    }

    @PostMapping("/material/{materialId}/complete")
    public ProgressResponse markMaterialCompleted(
            @PathVariable Long materialId,
            @AuthenticationPrincipal User currentUser) {
        return progressService.markMaterialCompleted(materialId, currentUser);
    }

    @GetMapping("/recent")
    public List<ProgressResponse> getRecentlyAccessed(
            @AuthenticationPrincipal User currentUser) {
        return progressService.getRecentlyAccessed(currentUser);
    }
}
