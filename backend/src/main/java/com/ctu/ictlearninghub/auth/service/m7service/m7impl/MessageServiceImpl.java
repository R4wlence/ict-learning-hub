package com.ctu.ictlearninghub.auth.service.m7service.m7impl;

import com.ctu.ictlearninghub.auth.dto.m7dto.MessageResponse;
import com.ctu.ictlearninghub.auth.dto.m7dto.SendMessageRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.m7entity.Message;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m7repo.MessageRepository;
import com.ctu.ictlearninghub.auth.service.m7service.MessageService;
import com.ctu.ictlearninghub.auth.service.m7service.NotificationService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class MessageServiceImpl implements MessageService {
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public MessageServiceImpl(MessageRepository messageRepository, UserRepository userRepository,
                              NotificationService notificationService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public MessageResponse sendMessageToStudent(SendMessageRequest request, String adminEmail) {
        if (request == null || request.getStudentId() == null || request.getStudentId() <= 0
                || request.getContent() == null || request.getContent().isBlank()
                || request.getContent().trim().length() > 10000) {
            throw badRequest("A student and message content of 1 to 10000 characters are required");
        }
        User admin = findUser(adminEmail);
        requireRole(admin, Role.ADMIN, "Only administrators can send messages");
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> notFound("Student not found"));
        requireRole(student, Role.STUDENT, "Messages can only be sent to students");

        Message message = new Message();
        message.setSender(admin);
        message.setRecipient(student);
        message.setContent(request.getContent().trim());
        Message saved = messageRepository.save(message);
        notificationService.notifyUser(student,
                com.ctu.ictlearninghub.auth.entity.enums.NotificationType.NEW_MESSAGE,
                "New message from " + admin.getFullName(),
                "You received a new message.");
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> getStudentInbox(String studentEmail) {
        User student = findUser(studentEmail);
        requireRole(student, Role.STUDENT, "Only students can view a student inbox");
        return messageRepository.findByRecipientIdOrderBySentAtDesc(student.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> getSentMessagesForStudent(long studentId, String adminEmail) {
        User admin = findUser(adminEmail);
        requireRole(admin, Role.ADMIN, "Only administrators can view a student's messages");
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> notFound("Student not found"));
        requireRole(student, Role.STUDENT, "Messages can only be viewed for student accounts");
        return messageRepository.findBySenderIdAndRecipientIdOrderBySentAtAsc(admin.getId(), studentId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public MessageResponse markAsRead(long messageId, String studentEmail) {
        User student = findUser(studentEmail);
        requireRole(student, Role.STUDENT, "Only students can mark received messages as read");
        Message message = messageRepository.findByIdAndRecipientId(messageId, student.getId())
                .orElseThrow(() -> notFound("Message not found"));
        message.setRead(true);
        return toResponse(messageRepository.save(message));
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String studentEmail) {
        User student = findUser(studentEmail);
        requireRole(student, Role.STUDENT, "Only students have an unread message count");
        return messageRepository.countByRecipientIdAndReadFalse(student.getId());
    }

    private MessageResponse toResponse(Message message) {
        return new MessageResponse(message.getId(), message.getSender().getId(),
                message.getSender().getFullName(), message.getRecipient().getId(),
                message.getRecipient().getFullName(), message.getContent(),
                message.isRead(), message.getSentAt());
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> notFound("User not found"));
    }

    private void requireRole(User user, Role role, String message) {
        if (user.getRole() != role) {
            throw forbidden(message);
        }
    }

    private AccountNotVerifiedException forbidden(String message) {
        return new AccountNotVerifiedException(HttpStatus.FORBIDDEN.value(), message, Collections.emptyMap());
    }

    private IllegalArgumentException badRequest(String message) {
        return new IllegalArgumentException(HttpStatus.BAD_REQUEST.value(), message, Collections.emptyMap());
    }

    private ResourceNotFoundException notFound(String message) {
        return new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(), message, Collections.emptyMap());
    }
}
