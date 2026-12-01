package com.ctu.ictlearninghub.auth.service.m6service;

import com.ctu.ictlearninghub.auth.dto.m6dto.PersonalNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.PersonalNoteResponse;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;

import java.util.List;

public interface PersonalNoteService {
    PersonalNoteResponse createNote(PersonalNoteRequest request, String email);
    PersonalNoteResponse updateNote(long noteId, PersonalNoteRequest request, String email);
    void deleteNote(long noteId, String email);
    List<PersonalNoteResponse> getMyNotes(Long subjectId, YearLevel yearLevel, String email);
    PersonalNoteResponse getMyNoteById(long noteId, String email);
}
