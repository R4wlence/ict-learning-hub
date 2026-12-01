package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m3dto.BookmarkResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.m3service.BookmarkService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookmark")
public class BookmarkController {
    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @GetMapping
    public List<BookmarkResponse> getBookmarks(
            @AuthenticationPrincipal User currentUser) {
        return bookmarkService.getBookmarks(currentUser);
    }

    @PostMapping("/material/{materialId}")
    public ResponseEntity<BookmarkResponse> addBookmark(
            @PathVariable Long materialId,
            @AuthenticationPrincipal User currentUser) {
        BookmarkResponse response = bookmarkService.addBookmark(materialId, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/material/{materialId}")
    public ResponseEntity<Void> removeBookmark(
            @PathVariable Long materialId,
            @AuthenticationPrincipal User currentUser) {
        bookmarkService.removeBookmark(materialId, currentUser);
        return ResponseEntity.noContent().build();
    }
}
