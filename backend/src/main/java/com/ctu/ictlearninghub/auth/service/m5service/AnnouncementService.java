package com.ctu.ictlearninghub.auth.service.m5service;

import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementRequest;
import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementResponse;

import java.util.List;

public interface AnnouncementService {
    AnnouncementResponse createAnnouncement(AnnouncementRequest request, String adminEmail);
    AnnouncementResponse updateAnnouncement(long id, AnnouncementRequest request);
    void deleteAnnouncement(long id);
    List<AnnouncementResponse> getAllAnnouncementsForAdmin();
    List<AnnouncementResponse> getVisibleAnnouncementsForStudent(String studentEmail);
}
