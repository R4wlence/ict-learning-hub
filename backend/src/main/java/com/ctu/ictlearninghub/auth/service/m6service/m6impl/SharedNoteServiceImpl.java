package com.ctu.ictlearninghub.auth.service.m6service.m6impl;

import com.ctu.ictlearninghub.auth.dto.m6dto.CommentRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.CommentResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.ModerationRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReactionSummaryResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReportRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.ReportResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteDetailResponse;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.SharedNoteResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.ReactionType;
import com.ctu.ictlearninghub.auth.entity.enums.ReportStatus;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.entity.m6entity.PersonalNote;
import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNote;
import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNoteComment;
import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNoteReaction;
import com.ctu.ictlearninghub.auth.entity.m6entity.SharedNoteReport;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.repository.m6repo.PersonalNoteRepository;
import com.ctu.ictlearninghub.auth.repository.m6repo.SharedNoteCommentRepository;
import com.ctu.ictlearninghub.auth.repository.m6repo.SharedNoteReactionRepository;
import com.ctu.ictlearninghub.auth.repository.m6repo.SharedNoteReportRepository;
import com.ctu.ictlearninghub.auth.repository.m6repo.SharedNoteRepository;
import com.ctu.ictlearninghub.auth.service.m6service.SharedNoteService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class SharedNoteServiceImpl implements SharedNoteService {
    private final SharedNoteRepository sharedNoteRepository;
    private final SharedNoteCommentRepository commentRepository;
    private final SharedNoteReactionRepository reactionRepository;
    private final SharedNoteReportRepository reportRepository;
    private final PersonalNoteRepository personalNoteRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    public SharedNoteServiceImpl(SharedNoteRepository sharedNoteRepository,
                                 SharedNoteCommentRepository commentRepository,
                                 SharedNoteReactionRepository reactionRepository,
                                 SharedNoteReportRepository reportRepository,
                                 PersonalNoteRepository personalNoteRepository,
                                 SubjectRepository subjectRepository,
                                 UserRepository userRepository) {
        this.sharedNoteRepository = sharedNoteRepository;
        this.commentRepository = commentRepository;
        this.reactionRepository = reactionRepository;
        this.reportRepository = reportRepository;
        this.personalNoteRepository = personalNoteRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public SharedNoteResponse publishSharedNote(SharedNoteRequest request, String email) {
        validateNoteRequest(request);
        User author = findUser(email);
        SharedNote note = new SharedNote();
        note.setAuthor(author);
        note.setSubject(findAccessibleSubject(request.getSubjectId(), author));
        applyRequest(note, request);
        return toResponse(sharedNoteRepository.save(note));
    }

    @Override
    @Transactional
    public SharedNoteResponse publishFromPersonalNote(long personalNoteId, String email) {
        User author = findUser(email);
        PersonalNote personalNote = personalNoteRepository.findById(personalNoteId)
                .orElseThrow(() -> notFound("Personal note not found"));
        if (!personalNote.getUser().getId().equals(author.getId())) {
            throw forbidden("You can only share your own personal notes");
        }
        findAccessibleSubject(personalNote.getSubject().getId(), author);
        SharedNote sharedNote = new SharedNote();
        sharedNote.setAuthor(author);
        sharedNote.setSubject(personalNote.getSubject());
        sharedNote.setTitle(personalNote.getTitle());
        sharedNote.setContent(personalNote.getContent());
        return toResponse(sharedNoteRepository.save(sharedNote));
    }

    @Override
    @Transactional
    public SharedNoteResponse updateSharedNote(long sharedNoteId, SharedNoteRequest request, String email) {
        validateNoteRequest(request);
        User user = findUser(email);
        SharedNote note = findSharedNote(sharedNoteId);
        requireOwnerOrAdmin(note.getAuthor(), user, "You can only update your own shared notes");
        note.setSubject(findAccessibleSubject(request.getSubjectId(), user));
        applyRequest(note, request);
        return toResponse(sharedNoteRepository.save(note));
    }

    @Override
    @Transactional
    public void deleteSharedNote(long sharedNoteId, String email) {
        User user = findUser(email);
        SharedNote note = findSharedNote(sharedNoteId);
        requireOwnerOrAdmin(note.getAuthor(), user, "You can only delete your own shared notes");
        deleteNoteChildren(sharedNoteId);
        sharedNoteRepository.delete(note);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SharedNoteResponse> getFeed(Long subjectId, YearLevel filterYear, String email) {
        User user = findUser(email);
        List<YearLevel> levels = accessibleLevels(user, filterYear);
        List<SharedNote> notes;
        if (subjectId != null) {
            Subject subject = findAccessibleSubject(subjectId, user);
            if (filterYear != null && subject.getYearLevel() != filterYear) {
                throw badRequest("The subject does not belong to the requested year level");
            }
            notes = sharedNoteRepository
                    .findByHiddenFalseAndSubjectIdAndSubjectYearLevelInOrderByCreatedAtDesc(
                            subjectId, levels);
        } else {
            notes = sharedNoteRepository.findByHiddenFalseAndSubjectYearLevelInOrderByCreatedAtDesc(levels);
        }
        return notes.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SharedNoteDetailResponse getSharedNoteDetail(long sharedNoteId, String email) {
        User user = findUser(email);
        SharedNote note = findSharedNote(sharedNoteId);
        if (note.isHidden()) {
            requireOwnerOrAdmin(note.getAuthor(), user, "This shared note is not available");
        } else {
            findAccessibleSubject(note.getSubject().getId(), user);
        }
        List<CommentResponse> comments = commentRepository
                .findBySharedNoteIdOrderByCreatedAtAsc(sharedNoteId)
                .stream().map(this::toResponse).toList();
        ReactionType currentReaction = reactionRepository
                .findBySharedNoteIdAndUserId(sharedNoteId, user.getId())
                .map(SharedNoteReaction::getType).orElse(null);
        return new SharedNoteDetailResponse(toResponse(note), comments, currentReaction);
    }

    @Override
    @Transactional
    public CommentResponse addComment(long sharedNoteId, CommentRequest request, String email) {
        validateContent(request == null ? null : request.getContent(), "Comment");
        User author = findUser(email);
        SharedNote note = findVisibleSharedNote(sharedNoteId, author);
        SharedNoteComment comment = new SharedNoteComment();
        comment.setSharedNote(note);
        comment.setAuthor(author);
        comment.setContent(request.getContent().trim());
        return toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public CommentResponse updateComment(long commentId, CommentRequest request, String email) {
        validateContent(request == null ? null : request.getContent(), "Comment");
        User user = findUser(email);
        SharedNoteComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> notFound("Comment not found"));
        requireOwnerOrAdmin(comment.getAuthor(), user, "You can only update your own comments");
        ensureNoteAvailable(comment.getSharedNote(), user);
        comment.setContent(request.getContent().trim());
        return toResponse(commentRepository.save(comment));
    }

    @Override
    @Transactional
    public void deleteComment(long commentId, String email) {
        User user = findUser(email);
        SharedNoteComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> notFound("Comment not found"));
        requireOwnerOrAdmin(comment.getAuthor(), user, "You can only delete your own comments");
        ensureNoteAvailable(comment.getSharedNote(), user);
        commentRepository.delete(comment);
    }

    @Override
    @Transactional
    public ReactionSummaryResponse toggleReaction(long sharedNoteId, ReactionType type, String email) {
        if (type == null) {
            throw badRequest("A reaction type is required");
        }
        User user = findUser(email);
        findVisibleSharedNote(sharedNoteId, user);
        SharedNoteReaction reaction = reactionRepository
                .findBySharedNoteIdAndUserId(sharedNoteId, user.getId()).orElse(null);
        if (reaction != null && reaction.getType() == type) {
            reactionRepository.delete(reaction);
        } else if (reaction == null) {
            reaction = new SharedNoteReaction();
            reaction.setSharedNote(findSharedNote(sharedNoteId));
            reaction.setUser(user);
            reaction.setType(type);
            reactionRepository.save(reaction);
        } else {
            reaction.setType(type);
            reactionRepository.save(reaction);
        }
        return reactionSummary(sharedNoteId, user.getId());
    }

    @Override
    @Transactional
    public void reportSharedNote(long sharedNoteId, ReportRequest request, String email) {
        validateContent(request == null ? null : request.getReason(), "Report reason", 1000);
        User reporter = findUser(email);
        SharedNote note = findVisibleSharedNote(sharedNoteId, reporter);
        if (note.getAuthor().getId().equals(reporter.getId())) {
            throw badRequest("You cannot report your own shared note");
        }
        if (reportRepository.existsBySharedNoteIdAndReporterIdAndStatus(
                sharedNoteId, reporter.getId(), ReportStatus.PENDING)) {
            throw badRequest("You already have a pending report for this note");
        }
        SharedNoteReport report = new SharedNoteReport();
        report.setSharedNote(note);
        report.setReporter(reporter);
        report.setReason(request.getReason().trim());
        reportRepository.save(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SharedNoteResponse> getAllSharedNotesForAdmin(String adminEmail) {
        requireAdmin(findUser(adminEmail));
        return sharedNoteRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportResponse> getReportsForAdmin(ReportStatus status, String adminEmail) {
        requireAdmin(findUser(adminEmail));
        List<SharedNoteReport> reports = status == null
                ? reportRepository.findAllByOrderByCreatedAtDesc()
                : reportRepository.findByStatusOrderByCreatedAtDesc(status);
        return reports.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public ReportResponse moderateReport(long reportId, ModerationRequest request, String adminEmail) {
        User admin = findUser(adminEmail);
        requireAdmin(admin);
        if (request == null || request.getStatus() == null
                || request.getStatus() == ReportStatus.PENDING) {
            throw badRequest("Moderation status must be RESOLVED or DISMISSED");
        }
        if (request.getModeratorNotes() != null && request.getModeratorNotes().length() > 5000) {
            throw badRequest("Moderator notes must be 5000 characters or fewer");
        }
        SharedNoteReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> notFound("Report not found"));
        report.setStatus(request.getStatus());
        report.setModeratorNotes(trimToNull(request.getModeratorNotes()));
        report.setReviewedBy(admin);
        report.setReviewedAt(LocalDateTime.now());
        return toResponse(reportRepository.save(report));
    }

    @Override
    @Transactional
    public void setNoteVisibility(long sharedNoteId, boolean hidden, String adminEmail) {
        requireAdmin(findUser(adminEmail));
        SharedNote note = findSharedNote(sharedNoteId);
        note.setHidden(hidden);
        sharedNoteRepository.save(note);
    }

    private void validateNoteRequest(SharedNoteRequest request) {
        if (request == null || request.getSubjectId() == null || request.getSubjectId() <= 0
                || request.getTitle() == null || request.getTitle().isBlank()
                || request.getTitle().trim().length() > 200
                || request.getContent() == null || request.getContent().isBlank()) {
            throw badRequest("A valid subject, title, and content are required");
        }
    }

    private void validateContent(String content, String label) {
        validateContent(content, label, 5000);
    }

    private void validateContent(String content, String label, int maximumLength) {
        if (content == null || content.isBlank() || content.trim().length() > maximumLength) {
            throw badRequest(label + " must contain between 1 and " + maximumLength + " characters");
        }
    }

    private void applyRequest(SharedNote note, SharedNoteRequest request) {
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent().trim());
    }

    private List<YearLevel> accessibleLevels(User user, YearLevel filterYear) {
        if (isAdmin(user)) {
            return filterYear == null ? List.of(YearLevel.values()) : List.of(filterYear);
        }
        if (user.getYearLevel() == null) {
            throw forbidden("A year level is required to view shared notes");
        }
        if (filterYear != null) {
            validateYearAccess(user, filterYear);
            return List.of(filterYear);
        }
        return YearLevel.levelsThrough(user.getYearLevel());
    }

    private Subject findAccessibleSubject(Long subjectId, User user) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> notFound("Subject not found"));
        if (!isAdmin(user)) {
            if (user.getYearLevel() == null || subject.getYearLevel() == null
                    || !user.getYearLevel().canAccess(subject.getYearLevel())) {
                throw forbidden("You do not have access to this subject");
            }
        }
        return subject;
    }

    private void validateYearAccess(User user, YearLevel yearLevel) {
        if (user.getYearLevel() == null || !user.getYearLevel().canAccess(yearLevel)) {
            throw forbidden("You do not have access to this year level");
        }
    }

    private SharedNote findVisibleSharedNote(long noteId, User user) {
        SharedNote note = findSharedNote(noteId);
        ensureNoteAvailable(note, user);
        return note;
    }

    private void ensureNoteAvailable(SharedNote note, User user) {
        if (note.isHidden()) {
            requireOwnerOrAdmin(note.getAuthor(), user, "This shared note is not available");
        } else {
            findAccessibleSubject(note.getSubject().getId(), user);
        }
    }

    private void requireOwnerOrAdmin(User owner, User user, String message) {
        if (!owner.getId().equals(user.getId()) && !isAdmin(user)) {
            throw forbidden(message);
        }
    }

    private void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw forbidden("Only administrators can perform this action");
        }
    }

    private boolean isAdmin(User user) {
        return user.getRole() == Role.ADMIN;
    }

    private void deleteNoteChildren(long sharedNoteId) {
        commentRepository.deleteBySharedNoteId(sharedNoteId);
        reactionRepository.deleteBySharedNoteId(sharedNoteId);
        reportRepository.deleteBySharedNoteId(sharedNoteId);
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> notFound("User not found"));
    }

    private SharedNote findSharedNote(long noteId) {
        return sharedNoteRepository.findById(noteId)
                .orElseThrow(() -> notFound("Shared note not found"));
    }

    private SharedNoteResponse toResponse(SharedNote note) {
        User author = note.getAuthor();
        Subject subject = note.getSubject();
        return new SharedNoteResponse(note.getId(), note.getTitle(), note.getContent(),
                subject.getId(), subject.getTitle(), author.getId(), author.getFullName(),
                note.getCreatedAt(), note.getUpdatedAt(),
                commentRepository.countBySharedNoteId(note.getId()),
                reactionCounts(note.getId()), note.isHidden());
    }

    private CommentResponse toResponse(SharedNoteComment comment) {
        return new CommentResponse(comment.getId(), comment.getSharedNote().getId(),
                comment.getAuthor().getId(), comment.getAuthor().getFullName(),
                comment.getContent(), comment.getCreatedAt(), comment.getUpdatedAt());
    }

    private ReportResponse toResponse(SharedNoteReport report) {
        User reviewedBy = report.getReviewedBy();
        return new ReportResponse(report.getId(), report.getSharedNote().getId(),
                report.getSharedNote().getTitle(), report.getReporter().getId(),
                report.getReporter().getFullName(), report.getReason(), report.getStatus(),
                report.getModeratorNotes(), reviewedBy == null ? null : reviewedBy.getId(),
                reviewedBy == null ? null : reviewedBy.getFullName(),
                report.getCreatedAt(), report.getReviewedAt());
    }

    private ReactionSummaryResponse reactionSummary(long sharedNoteId, long userId) {
        ReactionType current = reactionRepository.findBySharedNoteIdAndUserId(sharedNoteId, userId)
                .map(SharedNoteReaction::getType).orElse(null);
        return new ReactionSummaryResponse(sharedNoteId, reactionCounts(sharedNoteId), current);
    }

    private Map<ReactionType, Long> reactionCounts(long sharedNoteId) {
        Map<ReactionType, Long> counts = new EnumMap<>(ReactionType.class);
        for (ReactionType type : ReactionType.values()) {
            counts.put(type, reactionRepository.countBySharedNoteIdAndType(sharedNoteId, type));
        }
        return counts;
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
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
