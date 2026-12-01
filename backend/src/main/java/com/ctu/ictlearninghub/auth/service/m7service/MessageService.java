package com.ctu.ictlearninghub.auth.service.m7service;

import com.ctu.ictlearninghub.auth.dto.m7dto.MessageResponse;
import com.ctu.ictlearninghub.auth.dto.m7dto.SendMessageRequest;

import java.util.List;

public interface MessageService {
    MessageResponse sendMessageToStudent(SendMessageRequest request, String adminEmail);
    List<MessageResponse> getStudentInbox(String studentEmail);
    List<MessageResponse> getSentMessagesForStudent(long studentId, String adminEmail);
    MessageResponse markAsRead(long messageId, String studentEmail);
    long getUnreadCount(String studentEmail);
}
