package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.dto.m4dto.QuizOptionRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizQuestionRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizRequest;
import com.ctu.ictlearninghub.auth.dto.m5dto.AnnouncementRequest;
import com.ctu.ictlearninghub.auth.dto.m5dto.GlobalSearchResponse;
import com.ctu.ictlearninghub.auth.dto.m5dto.StudentDashboardResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.entity.m3entity.StudentProgress;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.repository.m3repo.StudentProgressRepository;
import com.ctu.ictlearninghub.auth.service.m5service.AnnouncementService;
import com.ctu.ictlearninghub.auth.service.m5service.DashboardService;
import com.ctu.ictlearninghub.auth.service.m5service.SearchService;
import com.ctu.ictlearninghub.auth.service.m4service.QuizService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ModuleFiveIntegrationTest {
    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private SearchService searchService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private LearningMaterialRepository materialRepository;

    @Autowired
    private StudentProgressRepository progressRepository;

    @Test
    void announcementsDashboardAndSearchRespectStudentYearLevel() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        User student = saveUser("student-" + suffix + "@example.com", "Student", Role.STUDENT,
                YearLevel.FIRST_YEAR);
        User admin = saveUser("admin-" + suffix + "@example.com", "Admin", Role.ADMIN,
                YearLevel.THIRD_YEAR);

        Subject subject = new Subject();
        subject.setCode("M5" + suffix);
        subject.setTitle("ICT Foundations " + suffix);
        subject.setYearLevel(YearLevel.FIRST_YEAR);
        subject = subjectRepository.save(subject);

        LearningMaterial material = new LearningMaterial();
        material.setSubject(subject);
        material.setTitle("ICT learning guide " + suffix);
        material.setContentBody("A guide about ICT foundations.");
        material.setFileUrl("https://example.com/guide.pdf");
        material.setOrderIndex(0);
        material = materialRepository.save(material);

        AnnouncementRequest visibleAnnouncement = new AnnouncementRequest();
        visibleAnnouncement.setTitle("ICT campus notice " + suffix);
        visibleAnnouncement.setContent("A notice for all students.");
        announcementService.createAnnouncement(visibleAnnouncement, admin.getEmail());

        AnnouncementRequest hiddenAnnouncement = new AnnouncementRequest();
        hiddenAnnouncement.setTitle("ICT upper-year notice " + suffix);
        hiddenAnnouncement.setContent("A notice for third-year students.");
        hiddenAnnouncement.setTargetYearLevel(YearLevel.THIRD_YEAR);
        announcementService.createAnnouncement(hiddenAnnouncement, admin.getEmail());

        StudentProgress progress = new StudentProgress();
        progress.setUser(student);
        progress.setMaterial(material);
        progress.setCompletedAt(LocalDateTime.now());
        progressRepository.save(progress);

        QuizRequest quizRequest = createQuizRequest(subject.getId(), suffix);
        quizService.createQuiz(quizRequest);

        StudentDashboardResponse dashboard =
                dashboardService.getStudentDashboard(student.getEmail());
        assertEquals(1, dashboard.getAccessibleSubjectCount());
        assertEquals(1, dashboard.getAccessibleMaterialCount());
        assertEquals(1, dashboard.getCompletedMaterialCount());
        assertEquals(1, dashboard.getAnnouncements().size());

        GlobalSearchResponse results =
                searchService.searchResources("ICT", null, null, student.getEmail());
        assertTrue(results.getResults().stream().anyMatch(result -> result.getCategory().equals("subject")));
        assertTrue(results.getResults().stream().anyMatch(result -> result.getCategory().equals("material")
                && result.isCompleted()));
        assertTrue(results.getResults().stream().anyMatch(result -> result.getCategory().equals("quiz")));

        assertThrows(AccountNotVerifiedException.class,
                () -> searchService.searchResources(
                        "ICT", YearLevel.THIRD_YEAR, "all", student.getEmail()));
    }

    private User saveUser(String email, String name, Role role, YearLevel yearLevel) {
        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPassword("not-used");
        user.setRole(role);
        user.setYearLevel(yearLevel);
        user.setVerified(true);
        return userRepository.save(user);
    }

    private QuizRequest createQuizRequest(Long subjectId, String suffix) {
        QuizOptionRequest incorrect = new QuizOptionRequest();
        incorrect.setOptionText("Incorrect answer");
        incorrect.setCorrect(false);
        QuizOptionRequest correct = new QuizOptionRequest();
        correct.setOptionText("Correct answer");
        correct.setCorrect(true);

        QuizQuestionRequest question = new QuizQuestionRequest();
        question.setQuestionText("ICT test question");
        question.setOptions(List.of(incorrect, correct));

        QuizRequest quiz = new QuizRequest();
        quiz.setSubjectId(subjectId);
        quiz.setTitle("ICT quiz " + suffix);
        quiz.setPublished(true);
        quiz.setQuestions(List.of(question));
        return quiz;
    }
}
