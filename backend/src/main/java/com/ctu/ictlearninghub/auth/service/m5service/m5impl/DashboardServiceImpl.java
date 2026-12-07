package com.ctu.ictlearninghub.auth.service.m5service.m5impl;

import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementResponse;
import com.ctu.ictlearninghub.auth.dto.m5dto.StudentDashboardResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.repository.m3repo.StudentProgressRepository;
import com.ctu.ictlearninghub.auth.repository.m4repo.QuizAttemptRepository;
import com.ctu.ictlearninghub.auth.repository.m5repo.AnnouncementRepository;
import com.ctu.ictlearninghub.auth.service.m5service.DashboardService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final LearningMaterialRepository materialRepository;
    private final StudentProgressRepository progressRepository;
    private final QuizAttemptRepository quizAttemptRepository;
    private final AnnouncementRepository announcementRepository;

    public DashboardServiceImpl(
            UserRepository userRepository,
            SubjectRepository subjectRepository,
            LearningMaterialRepository materialRepository,
            StudentProgressRepository progressRepository,
            QuizAttemptRepository quizAttemptRepository,
            AnnouncementRepository announcementRepository) {
        this.userRepository = userRepository;
        this.subjectRepository = subjectRepository;
        this.materialRepository = materialRepository;
        this.progressRepository = progressRepository;
        this.quizAttemptRepository = quizAttemptRepository;
        this.announcementRepository = announcementRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard(String studentEmail) {
        User student = userRepository.findByEmailIgnoreCase(
                        studentEmail == null ? "" : studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        HttpStatus.NOT_FOUND.value(),
                        "User not found",
                        Collections.emptyMap()
                ));
        if (student.getRole() != Role.STUDENT || student.getYearLevel() == null) {
            throw new AccountNotVerifiedException(
                    HttpStatus.FORBIDDEN.value(),
                    "A student account with a year level is required for this dashboard",
                    Collections.emptyMap()
            );
        }

        List<YearLevel> accessibleLevels = resolveUnlockedYearLevels(student.getYearLevel());
        List<AnnouncementResponse> announcements = announcementRepository
                .findTop5VisibleForStudent(accessibleLevels, PageRequest.of(0, 5))
                .stream()
                .map(announcement -> new AnnouncementResponse(
                        announcement.getId(),
                        announcement.getTitle(),
                        announcement.getContent(),
                        announcement.getTargetYearLevel(),
                        announcement.isPinned(),
                        announcement.isActive(),
                        announcement.getCreatedBy() == null ? null : announcement.getCreatedBy().getId(),
                        announcement.getCreatedBy() == null
                                ? null
                                : announcement.getCreatedBy().getFullName(),
                        announcement.getCreatedAt(),
                        announcement.getUpdatedAt()))
                .toList();

        return new StudentDashboardResponse(
                student.getId(),
                student.getFullName(),
                student.getYearLevel(),
                subjectRepository.countByYearLevelIn(accessibleLevels),
                materialRepository.countBySubject_YearLevelInAndApprovedTrue(accessibleLevels),
                progressRepository.countByUser_IdAndCompletedAtIsNotNull(student.getId()),
                quizAttemptRepository.countByUser_Id(student.getId()),
                announcements
        );
    }

    private List<YearLevel> resolveUnlockedYearLevels(YearLevel userLevel) {
        return YearLevel.levelsThrough(userLevel);
    }
}
