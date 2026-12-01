package com.ctu.ictlearninghub.auth.service.m7service.m7impl;

import com.ctu.ictlearninghub.auth.dto.m7dto.NotificationResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.NotificationType;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m5entity.Announcement;
import com.ctu.ictlearninghub.auth.entity.m7entity.Notification;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m7repo.NotificationRepository;
import com.ctu.ictlearninghub.auth.service.m7service.NotificationService;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(NotificationRepository notificationRepository,
                                   UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public void notifyUser(User recipient, NotificationType type, String title, String message) {
        if (recipient == null || recipient.getId() == null || type == null || title == null
                || title.isBlank() || title.trim().length() > 200
                || message == null || message.isBlank()) {
            throw badRequest("A recipient, notification type, title, and message are required");
        }
        Notification notification = new Notification();
        notification.setRecipient(recipient);
        notification.setType(type);
        notification.setTitle(title.trim());
        notification.setMessage(message.trim());
        notificationRepository.save(notification);
    }

    @Override
    @Transactional
    public void notifyNewMaterial(LearningMaterial material) {
        if (material == null || material.getSubject() == null
                || material.getSubject().getYearLevel() == null) {
            throw badRequest("Learning material and its subject year level are required");
        }
        YearLevel materialYear = material.getSubject().getYearLevel();
        String title = "New learning material";
        String message = material.getTitle() + " is now available in "
                + material.getSubject().getTitle() + ".";
        createForStudents(userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.STUDENT
                        && user.getYearLevel() != null
                        && user.getYearLevel().canAccess(materialYear))
                .toList(), NotificationType.NEW_MATERIAL, title, message);
    }

    @Override
    @Transactional
    public void notifyNewAnnouncement(Announcement announcement) {
        if (announcement == null || announcement.getTitle() == null) {
            throw badRequest("Announcement and title are required");
        }
        if (!announcement.isActive()) {
            return;
        }
        YearLevel targetYear = announcement.getTargetYearLevel();
        List<User> recipients = userRepository.findAll().stream()
                .filter(user -> user.getRole() == Role.STUDENT
                        && user.getYearLevel() != null
                        && (targetYear == null || YearLevel.levelsThrough(user.getYearLevel())
                        .contains(targetYear)))
                .toList();
        createForStudents(recipients, NotificationType.NEW_ANNOUNCEMENT,
                "New announcement", announcement.getTitle());
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications(String email) {
        User recipient = findUser(email);
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipient.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount(String email) {
        User recipient = findUser(email);
        return notificationRepository.countByRecipientIdAndReadFalse(recipient.getId());
    }

    @Override
    @Transactional
    public NotificationResponse markAsRead(long notificationId, String email) {
        User recipient = findUser(email);
        Notification notification = notificationRepository
                .findByIdAndRecipientId(notificationId, recipient.getId())
                .orElseThrow(() -> notFound("Notification not found"));
        notification.setRead(true);
        return toResponse(notificationRepository.save(notification));
    }

    @Override
    @Transactional
    public void markAllAsRead(String email) {
        User recipient = findUser(email);
        notificationRepository.markAllAsReadByRecipientId(recipient.getId());
    }

    private void createForStudents(List<User> students, NotificationType type,
                                  String title, String message) {
        List<Notification> notifications = students.stream().map(student -> {
            Notification notification = new Notification();
            notification.setRecipient(student);
            notification.setType(type);
            notification.setTitle(title);
            notification.setMessage(message);
            return notification;
        }).toList();
        if (!notifications.isEmpty()) {
            notificationRepository.saveAll(notifications);
        }
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getType(),
                notification.getTitle(), notification.getMessage(),
                notification.isRead(), notification.getCreatedAt());
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> notFound("User not found"));
    }

    private IllegalArgumentException badRequest(String message) {
        return new IllegalArgumentException(HttpStatus.BAD_REQUEST.value(), message, Collections.emptyMap());
    }

    private ResourceNotFoundException notFound(String message) {
        return new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(), message, Collections.emptyMap());
    }
}
