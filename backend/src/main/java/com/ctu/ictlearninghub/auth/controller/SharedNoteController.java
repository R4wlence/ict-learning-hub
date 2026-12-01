package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m6dto.CommentRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.CommentResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.ModerationRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReactionSummaryResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReportRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReportResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteDetailResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;
import com.ctu.ictlearninghub.auth.entity.enums.ReportStatus;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.service.m6service.SharedNoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sharednote")
public class SharedNoteController {
    private final SharedNoteService sharedNoteService;

    public SharedNoteController(SharedNoteService sharedNoteService) {
        this.sharedNoteService = sharedNoteService;
    }

    @PostMapping
    public ResponseEntity<SharedNoteResponse> publishNote(
            @RequestBody SharedNoteRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sharedNoteService.publishSharedNote(request, currentUser.getEmail()));
    }

    @PostMapping("/promote/{personalNoteId}")
    public ResponseEntity<SharedNoteResponse> promotePersonalNote(
            @PathVariable long personalNoteId,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sharedNoteService.publishFromPersonalNote(personalNoteId, currentUser.getEmail()));
    }

    @PutMapping("/{sharedNoteId}")
    public SharedNoteResponse updateNote(
            @PathVariable long sharedNoteId,
            @RequestBody SharedNoteRequest request,
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.updateSharedNote(sharedNoteId, request, currentUser.getEmail());
    }

    @DeleteMapping("/{sharedNoteId}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable long sharedNoteId,
            @AuthenticationPrincipal User currentUser) {
        sharedNoteService.deleteSharedNote(sharedNoteId, currentUser.getEmail());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<SharedNoteResponse> getFeed(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) YearLevel yearLevel,
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.getFeed(subjectId, yearLevel, currentUser.getEmail());
    }

    @GetMapping("/{sharedNoteId}")
    public SharedNoteDetailResponse getNoteDetail(
            @PathVariable long sharedNoteId,
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.getSharedNoteDetail(sharedNoteId, currentUser.getEmail());
    }

    @PostMapping("/{sharedNoteId}/comments")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable long sharedNoteId,
            @RequestBody CommentRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sharedNoteService.addComment(sharedNoteId, request, currentUser.getEmail()));
    }

    @PutMapping("/comments/{commentId}")
    public CommentResponse updateComment(
            @PathVariable long commentId,
            @RequestBody CommentRequest request,
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.updateComment(commentId, request, currentUser.getEmail());
    }

    @DeleteMapping("/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable long commentId,
            @AuthenticationPrincipal User currentUser) {
        sharedNoteService.deleteComment(commentId, currentUser.getEmail());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{sharedNoteId}/reactions")
    public ReactionSummaryResponse reactToNote(
            @PathVariable long sharedNoteId,
            @RequestParam ReactionType type,
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.toggleReaction(sharedNoteId, type, currentUser.getEmail());
    }

    @PostMapping("/{sharedNoteId}/reports")
    public ResponseEntity<Void> reportNote(
            @PathVariable long sharedNoteId,
            @RequestBody ReportRequest request,
            @AuthenticationPrincipal User currentUser) {
        sharedNoteService.reportSharedNote(sharedNoteId, request, currentUser.getEmail());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin")
    public List<SharedNoteResponse> getAllForAdmin(
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.getAllSharedNotesForAdmin(currentUser.getEmail());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/reports")
    public List<ReportResponse> getReports(
            @RequestParam(required = false) ReportStatus status,
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.getReportsForAdmin(status, currentUser.getEmail());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/admin/reports/{reportId}")
    public ReportResponse moderateReport(
            @PathVariable long reportId,
            @RequestBody ModerationRequest request,
            @AuthenticationPrincipal User currentUser) {
        return sharedNoteService.moderateReport(reportId, request, currentUser.getEmail());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/admin/{sharedNoteId}/visibility")
    public ResponseEntity<Void> toggleVisibility(
            @PathVariable long sharedNoteId,
            @RequestParam boolean hidden,
            @AuthenticationPrincipal User currentUser) {
        sharedNoteService.setNoteVisibility(sharedNoteId, hidden, currentUser.getEmail());
        return ResponseEntity.noContent().build();
    }
}
