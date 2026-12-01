package com.ctu.ictlearninghub.auth.service.m5service.m5impl;

import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementRequest;
import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m5entity.Announcement;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m5repo.AnnouncementRepository;
import com.ctu.ictlearninghub.auth.service.m5service.AnnouncementService;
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
public class AnnouncementServiceImpl implements AnnouncementService {
    private final AnnouncementRepository announcementRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public AnnouncementServiceImpl(
            AnnouncementRepository announcementRepository,
            UserRepository userRepository,
            NotificationService notificationService) {
        this.announcementRepository = announcementRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public AnnouncementResponse createAnnouncement(AnnouncementRequest request, String adminEmail) {
        validateRequest(request);
        User admin = findUser(adminEmail);
        if (admin.getRole() != Role.ADMIN) {
            throw forbidden("Only administrators can create announcements");
        }

        Announcement announcement = new Announcement();
        announcement.setCreatedBy(admin);
        applyRequest(announcement, request, true);
        Announcement saved = announcementRepository.save(announcement);
        notificationService.notifyNewAnnouncement(saved);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public AnnouncementResponse updateAnnouncement(long id, AnnouncementRequest request) {
        validateRequest(request);
        Announcement announcement = findAnnouncement(id);
        applyRequest(announcement, request, false);
        return toResponse(announcementRepository.save(announcement));
    }

    @Override
    @Transactional
    public void deleteAnnouncement(long id) {
        announcementRepository.delete(findAnnouncement(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAllAnnouncementsForAdmin() {
        return announcementRepository.findAllByOrderByPinnedDescCreatedAtDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getVisibleAnnouncementsForStudent(String studentEmail) {
        User student = findUser(studentEmail);
        if (student.getYearLevel() == null) {
            throw forbidden("A year level is required to view announcements");
        }
        return announcementRepository.findVisibleForStudent(
                        YearLevel.levelsThrough(student.getYearLevel()))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private void applyRequest(
            Announcement announcement,
            AnnouncementRequest request,
            boolean creating) {
        announcement.setTitle(request.getTitle().trim());
        announcement.setContent(request.getContent().trim());
        announcement.setTargetYearLevel(request.getTargetYearLevel());
        if (request.getPinned() != null) {
            announcement.setPinned(request.getPinned());
        }
        if (request.getActive() != null) {
            announcement.setActive(request.getActive());
        } else if (creating) {
            announcement.setActive(true);
        }
    }

    private void validateRequest(AnnouncementRequest request) {
        if (request == null
                || request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getTitle().trim().length() > 200
                || request.getContent() == null
                || request.getContent().isBlank()) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Announcement title and content are required",
                    Collections.emptyMap()
            );
        }
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> notFound("User not found"));
    }

    private Announcement findAnnouncement(long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> notFound("Announcement not found"));
    }

    private AnnouncementResponse toResponse(Announcement announcement) {
        User creator = announcement.getCreatedBy();
        return new AnnouncementResponse(
                announcement.getId(),
                announcement.getTitle(),
                announcement.getContent(),
                announcement.getTargetYearLevel(),
                announcement.isPinned(),
                announcement.isActive(),
                creator == null ? null : creator.getId(),
                creator == null ? null : creator.getFullName(),
                announcement.getCreatedAt(),
                announcement.getUpdatedAt()
        );
    }

    private AccountNotVerifiedException forbidden(String message) {
        return new AccountNotVerifiedException(
                HttpStatus.FORBIDDEN.value(),
                message,
                Collections.emptyMap()
        );
    }

    private ResourceNotFoundException notFound(String message) {
        return new ResourceNotFoundException(
                HttpStatus.NOT_FOUND.value(),
                message,
                Collections.emptyMap()
        );
    }
}
