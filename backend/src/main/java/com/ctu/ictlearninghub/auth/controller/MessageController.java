package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m7dto.MessageResponse;
import com.ctu.ictlearninghub.auth.dto.m7dto.SendMessageRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.m7service.MessageService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/message")
public class MessageController {
    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(
            @RequestBody SendMessageRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(messageService.sendMessageToStudent(request, currentUser.getEmail()));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/inbox")
    public List<MessageResponse> getMyMessages(@AuthenticationPrincipal User currentUser) {
        return messageService.getStudentInbox(currentUser.getEmail());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/student/{studentId}")
    public List<MessageResponse> getMessagesByStudent(
            @PathVariable long studentId,
            @AuthenticationPrincipal User currentUser) {
        return messageService.getSentMessagesForStudent(studentId, currentUser.getEmail());
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PutMapping("/{messageId}/read")
    public MessageResponse markAsRead(
            @PathVariable long messageId,
            @AuthenticationPrincipal User currentUser) {
        return messageService.markAsRead(messageId, currentUser.getEmail());
    }

    @PreAuthorize("hasRole('STUDENT')")
    @GetMapping("/unread-count")
    public long getUnreadCount(@AuthenticationPrincipal User currentUser) {
        return messageService.getUnreadCount(currentUser.getEmail());
    }
}
