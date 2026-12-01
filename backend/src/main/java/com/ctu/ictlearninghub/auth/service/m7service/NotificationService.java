package com.ctu.ictlearninghub.auth.service.m7service;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.NotificationType;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m5entity.Announcement;
import com.ctu.ictlearninghub.auth.dto.m7dto.NotificationResponse;

import java.util.List;

public interface NotificationService {
    void notifyUser(User recipient, NotificationType type, String title, String message);
    void notifyNewMaterial(LearningMaterial material);
    void notifyNewAnnouncement(Announcement announcement);
    List<NotificationResponse> getMyNotifications(String email);
    long getUnreadCount(String email);
    NotificationResponse markAsRead(long notificationId, String email);
    void markAllAsRead(String email);
}
