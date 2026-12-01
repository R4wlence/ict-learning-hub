package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m6dto.PersonalNoteRequest;
import com.ctu.ictlearninghub.auth.dto.m6dto.PersonalNoteResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.service.m6service.PersonalNoteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/personalnote")
public class PersonalNoteController {
    private final PersonalNoteService personalNoteService;

    public PersonalNoteController(PersonalNoteService personalNoteService) {
        this.personalNoteService = personalNoteService;
    }

    @PostMapping
    public ResponseEntity<PersonalNoteResponse> createNote(
            @RequestBody PersonalNoteRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(personalNoteService.createNote(request, currentUser.getEmail()));
    }

    @PutMapping("/{noteId}")
    public PersonalNoteResponse updateNote(
            @PathVariable long noteId,
            @RequestBody PersonalNoteRequest request,
            @AuthenticationPrincipal User currentUser) {
        return personalNoteService.updateNote(noteId, request, currentUser.getEmail());
    }

    @DeleteMapping("/{noteId}")
    public ResponseEntity<Void> deleteNote(
            @PathVariable long noteId,
            @AuthenticationPrincipal User currentUser) {
        personalNoteService.deleteNote(noteId, currentUser.getEmail());
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public List<PersonalNoteResponse> getMyNotes(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) YearLevel yearLevel,
            @AuthenticationPrincipal User currentUser) {
        return personalNoteService.getMyNotes(subjectId, yearLevel, currentUser.getEmail());
    }

    @GetMapping("/{noteId}")
    public PersonalNoteResponse getMyNoteById(
            @PathVariable long noteId,
            @AuthenticationPrincipal User currentUser) {
        return personalNoteService.getMyNoteById(noteId, currentUser.getEmail());
    }
}
