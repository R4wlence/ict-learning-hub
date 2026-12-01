package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.dto.m6dto.CommentRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ModerationRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.PersonalNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReportRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;
import com.ctu.ictlearninghub.auth.entity.enums.ReportStatus;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.service.m6service.PersonalNoteService;
import com.ctu.ictlearninghub.auth.service.m6service.SharedNoteService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class ModuleSixIntegrationTest {
    @Autowired
    private PersonalNoteService personalNoteService;

    @Autowired
    private SharedNoteService sharedNoteService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Test
    void personalNotesSharingReactionsAndModerationWorkTogether() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        User author = saveUser("author-" + suffix + "@example.com", Role.STUDENT);
        User reader = saveUser("reader-" + suffix + "@example.com", Role.STUDENT);
        User admin = saveUser("admin-" + suffix + "@example.com", Role.ADMIN);
        Subject subject = new Subject();
        subject.setCode("M6" + suffix);
        subject.setTitle("Module six " + suffix);
        subject.setYearLevel(YearLevel.FIRST_YEAR);
        subject = subjectRepository.save(subject);
        Subject upperYearSubjectDraft = new Subject();
        upperYearSubjectDraft.setCode("M6U" + suffix);
        upperYearSubjectDraft.setTitle("Upper year module six " + suffix);
        upperYearSubjectDraft.setYearLevel(YearLevel.THIRD_YEAR);
        Subject upperYearSubject = subjectRepository.save(upperYearSubjectDraft);

        PersonalNoteRequest personalRequest = new PersonalNoteRequest();
        personalRequest.setSubjectId(subject.getId());
        personalRequest.setTitle("My notes");
        personalRequest.setContent("Private until shared");
        Long personalNoteId = personalNoteService.createNote(personalRequest, author.getEmail()).getId();

        assertThrows(AccountNotVerifiedException.class,
                () -> personalNoteService.getMyNoteById(personalNoteId, reader.getEmail()));
        assertThrows(AccountNotVerifiedException.class,
                () -> personalNoteService.getMyNoteById(personalNoteId, admin.getEmail()));
        PersonalNoteRequest inaccessibleNoteRequest = new PersonalNoteRequest();
        inaccessibleNoteRequest.setSubjectId(upperYearSubject.getId());
        inaccessibleNoteRequest.setTitle("Inaccessible");
        inaccessibleNoteRequest.setContent("Should not be accepted");
        assertThrows(AccountNotVerifiedException.class,
                () -> personalNoteService.createNote(inaccessibleNoteRequest, author.getEmail()));
        SharedNoteRequest inaccessibleSharedNoteRequest = new SharedNoteRequest();
        inaccessibleSharedNoteRequest.setSubjectId(upperYearSubject.getId());
        inaccessibleSharedNoteRequest.setTitle("Inaccessible");
        inaccessibleSharedNoteRequest.setContent("Should not be accepted");
        assertThrows(AccountNotVerifiedException.class,
                () -> sharedNoteService.publishSharedNote(inaccessibleSharedNoteRequest, author.getEmail()));

        SharedNoteResponse published =
                sharedNoteService.publishFromPersonalNote(personalNoteId, author.getEmail());
        assertTrue(sharedNoteService.getFeed(null, null, reader.getEmail()).stream()
                .anyMatch(note -> note.getId().equals(published.getId())));

        CommentRequest comment = new CommentRequest();
        comment.setContent("Helpful explanation");
        sharedNoteService.addComment(published.getId(), comment, reader.getEmail());
        assertEquals(1, sharedNoteService.getSharedNoteDetail(
                published.getId(), author.getEmail()).getComments().size());

        assertEquals(1L, sharedNoteService.toggleReaction(
                published.getId(), ReactionType.HELPFUL, reader.getEmail())
                .getReactions().get(ReactionType.HELPFUL));
        assertEquals(0L, sharedNoteService.toggleReaction(
                published.getId(), ReactionType.HELPFUL, reader.getEmail())
                .getReactions().get(ReactionType.HELPFUL));

        ReportRequest report = new ReportRequest();
        report.setReason("Please review this post");
        sharedNoteService.reportSharedNote(published.getId(), report, reader.getEmail());
        assertEquals(1, sharedNoteService.getReportsForAdmin(
                ReportStatus.PENDING, admin.getEmail()).size());

        ModerationRequest moderation = new ModerationRequest();
        moderation.setStatus(ReportStatus.RESOLVED);
        moderation.setModeratorNotes("Reviewed");
        var reportResponse = sharedNoteService.getReportsForAdmin(
                ReportStatus.PENDING, admin.getEmail()).getFirst();
        assertEquals(ReportStatus.RESOLVED, sharedNoteService.moderateReport(
                reportResponse.getId(), moderation, admin.getEmail()).getStatus());

        sharedNoteService.setNoteVisibility(published.getId(), true, admin.getEmail());
        assertFalse(sharedNoteService.getFeed(null, null, reader.getEmail()).stream()
                .anyMatch(note -> note.getId().equals(published.getId())));
        assertThrows(AccountNotVerifiedException.class,
                () -> sharedNoteService.getSharedNoteDetail(published.getId(), reader.getEmail()));
        assertTrue(sharedNoteService.getAllSharedNotesForAdmin(admin.getEmail()).stream()
                .anyMatch(note -> note.getId().equals(published.getId()) && note.isHidden()));
    }

    private User saveUser(String email, Role role) {
        User user = new User();
        user.setFullName(role + " module six");
        user.setEmail(email);
        user.setPassword("not-used");
        user.setRole(role);
        user.setYearLevel(YearLevel.FIRST_YEAR);
        user.setVerified(true);
        return userRepository.save(user);
    }
}
