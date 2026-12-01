package com.ctu.ictlearninghub.auth.service.m6service.m6impl;

import com.ctu.ictlearninghub.auth.dto.m6dto.PersonalNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.PersonalNoteResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.entity.m6entity.PersonalNote;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.repository.m6repo.PersonalNoteRepository;
import com.ctu.ictlearninghub.auth.service.m6service.PersonalNoteService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class PersonalNoteServiceImpl implements PersonalNoteService {
    private final PersonalNoteRepository personalNoteRepository;
    private final SubjectRepository subjectRepository;
    private final UserRepository userRepository;

    public PersonalNoteServiceImpl(PersonalNoteRepository personalNoteRepository,
                                   SubjectRepository subjectRepository,
                                   UserRepository userRepository) {
        this.personalNoteRepository = personalNoteRepository;
        this.subjectRepository = subjectRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public PersonalNoteResponse createNote(PersonalNoteRequest request, String email) {
        validateRequest(request);
        User user = findUser(email);
        Subject subject = findAccessibleSubject(request.getSubjectId(), user);
        PersonalNote note = new PersonalNote();
        note.setUser(user);
        note.setSubject(subject);
        applyRequest(note, request);
        return toResponse(personalNoteRepository.save(note));
    }

    @Override
    @Transactional
    public PersonalNoteResponse updateNote(long noteId, PersonalNoteRequest request, String email) {
        validateRequest(request);
        User user = findUser(email);
        PersonalNote note = findNote(noteId);
        requireOwner(note.getUser(), user, "You can only update your own personal notes");
        note.setSubject(findAccessibleSubject(request.getSubjectId(), user));
        applyRequest(note, request);
        return toResponse(personalNoteRepository.save(note));
    }

    @Override
    @Transactional
    public void deleteNote(long noteId, String email) {
        User user = findUser(email);
        PersonalNote note = findNote(noteId);
        requireOwner(note.getUser(), user, "You can only delete your own personal notes");
        personalNoteRepository.delete(note);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonalNoteResponse> getMyNotes(Long subjectId, YearLevel yearLevel, String email) {
        User user = findUser(email);
        if (yearLevel != null && requiresYearLevelRestrictions(user)) {
            validateYearAccess(user, yearLevel);
        }
        if (subjectId != null) {
            Subject subject = findAccessibleSubject(subjectId, user);
            if (yearLevel != null && subject.getYearLevel() != yearLevel) {
                throw badRequest("The subject does not belong to the requested year level");
            }
            return personalNoteRepository.findByUserIdAndSubjectIdOrderByUpdatedAtDesc(
                            user.getId(), subjectId)
                    .stream().map(this::toResponse).toList();
        }
        List<PersonalNote> notes = yearLevel == null
                ? personalNoteRepository.findByUserIdOrderByUpdatedAtDesc(user.getId())
                : personalNoteRepository.findByUserIdAndSubjectYearLevelOrderByUpdatedAtDesc(
                        user.getId(), yearLevel);
        return notes.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PersonalNoteResponse getMyNoteById(long noteId, String email) {
        User user = findUser(email);
        PersonalNote note = findNote(noteId);
        requireOwner(note.getUser(), user, "You can only view your own personal notes");
        return toResponse(note);
    }

    private void validateRequest(PersonalNoteRequest request) {
        if (request == null || request.getSubjectId() == null || request.getSubjectId() <= 0
                || request.getTitle() == null || request.getTitle().isBlank()
                || request.getTitle().trim().length() > 200
                || request.getContent() == null || request.getContent().isBlank()) {
            throw badRequest("A valid subject, title, and content are required");
        }
    }

    private void applyRequest(PersonalNote note, PersonalNoteRequest request) {
        note.setTitle(request.getTitle().trim());
        note.setContent(request.getContent().trim());
    }

    private Subject findAccessibleSubject(Long subjectId, User user) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> notFound("Subject not found"));
        if (requiresYearLevelRestrictions(user)) {
            if (user.getYearLevel() == null || subject.getYearLevel() == null
                    || !user.getYearLevel().canAccess(subject.getYearLevel())) {
                throw forbidden("You do not have access to this subject");
            }
        }
        return subject;
    }

    private void validateYearAccess(User user, YearLevel requestedYear) {
        if (user.getYearLevel() == null || requestedYear == null
                || !user.getYearLevel().canAccess(requestedYear)) {
            throw forbidden("You do not have access to this year level");
        }
    }

    private void requireOwner(User owner, User user, String message) {
        if (!owner.getId().equals(user.getId())) {
            throw forbidden(message);
        }
    }

    private boolean requiresYearLevelRestrictions(User user) {
        return user.getRole() != com.ctu.ictlearninghub.auth.entity.enums.Role.ADMIN;
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> notFound("User not found"));
    }

    private PersonalNote findNote(long noteId) {
        return personalNoteRepository.findById(noteId)
                .orElseThrow(() -> notFound("Personal note not found"));
    }

    private PersonalNoteResponse toResponse(PersonalNote note) {
        return new PersonalNoteResponse(note.getId(), note.getTitle(), note.getContent(),
                note.getSubject().getId(), note.getSubject().getTitle(),
                note.getCreatedAt(), note.getUpdatedAt());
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
