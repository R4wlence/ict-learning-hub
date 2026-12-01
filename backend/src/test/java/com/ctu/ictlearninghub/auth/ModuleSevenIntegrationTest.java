package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialRequest;
import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementRequest;
import com.ctu.ictlearninghub.auth.dto.m7dto.SendMessageRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.NotificationType;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.service.authservice.LearningMaterialService;
import com.ctu.ictlearninghub.auth.service.m5service.AnnouncementService;
import com.ctu.ictlearninghub.auth.service.m7service.MessageService;
import com.ctu.ictlearninghub.auth.service.m7service.NotificationService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ModuleSevenIntegrationTest {
    @Autowired
    private MessageService messageService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private LearningMaterialService learningMaterialService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Test
    void messagesAndNotificationsRespectRecipientsAndNotifyForNewContent() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        User admin = saveUser("admin-" + suffix + "@example.com", Role.ADMIN, YearLevel.THIRD_YEAR);
        User student = saveUser("student-" + suffix + "@example.com", Role.STUDENT, YearLevel.FIRST_YEAR);
        User otherStudent = saveUser("other-" + suffix + "@example.com", Role.STUDENT, YearLevel.SECOND_YEAR);
        User otherAdmin = saveUser("other-admin-" + suffix + "@example.com",
                Role.ADMIN, YearLevel.THIRD_YEAR);

        SendMessageRequest messageRequest = new SendMessageRequest();
        messageRequest.setStudentId(student.getId());
        messageRequest.setContent("Please review the new learning material.");
        var sentMessage = messageService.sendMessageToStudent(messageRequest, admin.getEmail());

        assertEquals(1, messageService.getUnreadCount(student.getEmail()));
        assertEquals(sentMessage.getId(), messageService.getStudentInbox(student.getEmail())
                .getFirst().getId());
        assertEquals(1, messageService.getSentMessagesForStudent(
                student.getId(), admin.getEmail()).size());
        assertThrows(AccountNotVerifiedException.class,
                () -> messageService.getStudentInbox(admin.getEmail()));
        assertThrows(com.ctu.ictlearninghub.common.exception.ResourceNotFoundException.class,
                () -> messageService.markAsRead(sentMessage.getId(), otherStudent.getEmail()));
        assertTrue(messageService.markAsRead(sentMessage.getId(), student.getEmail()).isRead());
        assertEquals(0, messageService.getUnreadCount(student.getEmail()));

        assertEquals(1, notificationService.getUnreadCount(student.getEmail()));
        assertThrows(com.ctu.ictlearninghub.common.exception.ResourceNotFoundException.class,
                () -> notificationService.markAsRead(
                        notificationService.getMyNotifications(student.getEmail()).getFirst().getId(),
                        otherStudent.getEmail()));
        notificationService.markAllAsRead(student.getEmail());
        assertEquals(0, notificationService.getUnreadCount(student.getEmail()));

        Subject subject = new Subject();
        subject.setCode("M7" + suffix);
        subject.setTitle("Module seven " + suffix);
        subject.setYearLevel(YearLevel.FIRST_YEAR);
        subject = subjectRepository.save(subject);

        MaterialRequest materialRequest = new MaterialRequest();
        materialRequest.setSubjectId(subject.getId());
        materialRequest.setTitle("New study guide");
        materialRequest.setFileUrl("https://example.com/study-guide.pdf");
        materialRequest.setContentBody("A new study guide.");
        materialRequest.setOrderIndex(0);
        learningMaterialService.createMaterial(materialRequest);
        assertTrue(notificationService.getMyNotifications(student.getEmail()).stream()
                .anyMatch(notification -> notification.getType() == NotificationType.NEW_MATERIAL));
        assertTrue(notificationService.getMyNotifications(otherStudent.getEmail()).stream()
                .anyMatch(notification -> notification.getType() == NotificationType.NEW_MATERIAL));

        AnnouncementRequest announcementRequest = new AnnouncementRequest();
        announcementRequest.setTitle("Upper-year announcement " + suffix);
        announcementRequest.setContent("A message for third-year students.");
        announcementRequest.setTargetYearLevel(YearLevel.THIRD_YEAR);
        announcementService.createAnnouncement(announcementRequest, admin.getEmail());
        assertTrue(notificationService.getMyNotifications(admin.getEmail()).isEmpty());
        assertTrue(notificationService.getMyNotifications(student.getEmail()).stream()
                .noneMatch(notification -> notification.getType() == NotificationType.NEW_ANNOUNCEMENT));
        assertTrue(notificationService.getMyNotifications(otherAdmin.getEmail()).isEmpty());

        User thirdYearStudent = saveUser("third-" + suffix + "@example.com",
                Role.STUDENT, YearLevel.THIRD_YEAR);
        announcementRequest.setTitle("Another upper-year announcement " + suffix);
        announcementService.createAnnouncement(announcementRequest, admin.getEmail());
        assertTrue(notificationService.getMyNotifications(thirdYearStudent.getEmail()).stream()
                .anyMatch(notification -> notification.getType() == NotificationType.NEW_ANNOUNCEMENT));

        var firstNotificationId = notificationService.getMyNotifications(student.getEmail())
                .stream().filter(notification -> notification.getType() == NotificationType.NEW_MATERIAL)
                .findFirst().orElseThrow().getId();
        assertTrue(notificationService.markAsRead(firstNotificationId, student.getEmail()).isRead());
    }

    private User saveUser(String email, Role role, YearLevel yearLevel) {
        User user = new User();
        user.setFullName(role + " module seven");
        user.setEmail(email);
        user.setPassword("not-used");
        user.setRole(role);
        user.setYearLevel(yearLevel);
        user.setVerified(true);
        return userRepository.save(user);
    }
}
