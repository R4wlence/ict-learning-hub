package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m7dto.NotificationResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.m7service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notification")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationResponse> getNotifications(
            @AuthenticationPrincipal User currentUser) {
        return notificationService.getMyNotifications(currentUser.getEmail());
    }

    @GetMapping("/unread-count")
    public long getUnreadCount(@AuthenticationPrincipal User currentUser) {
        return notificationService.getUnreadCount(currentUser.getEmail());
    }

    @PutMapping("/{notificationId}/read")
    public NotificationResponse markAsRead(
            @PathVariable long notificationId,
            @AuthenticationPrincipal User currentUser) {
        return notificationService.markAsRead(notificationId, currentUser.getEmail());
    }

    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(@AuthenticationPrincipal User currentUser) {
        notificationService.markAllAsRead(currentUser.getEmail());
        return ResponseEntity.noContent().build();
    }
}
