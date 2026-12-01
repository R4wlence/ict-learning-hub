package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementRequest;
import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.m5service.AnnouncementService;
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
@RequestMapping("/api/announcement")
public class AnnouncementController {
    private final AnnouncementService announcementService;

    public AnnouncementController(AnnouncementService announcementService) {
        this.announcementService = announcementService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<AnnouncementResponse> createAnnouncement(
            @RequestBody AnnouncementRequest request,
            @AuthenticationPrincipal User currentUser) {
        AnnouncementResponse response =
                announcementService.createAnnouncement(request, currentUser.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public AnnouncementResponse updateAnnouncement(
            @PathVariable long id,
            @RequestBody AnnouncementRequest request) {
        return announcementService.updateAnnouncement(id, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnouncement(@PathVariable long id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public List<AnnouncementResponse> getAllAnnouncementsAdmin() {
        return announcementService.getAllAnnouncementsForAdmin();
    }

    @GetMapping
    public List<AnnouncementResponse> getStudentAnnouncements(
            @AuthenticationPrincipal User currentUser) {
        return announcementService.getVisibleAnnouncementsForStudent(currentUser.getEmail());
    }
}
