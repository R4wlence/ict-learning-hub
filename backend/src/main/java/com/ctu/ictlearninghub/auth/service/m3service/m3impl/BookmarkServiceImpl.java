package com.ctu.ictlearninghub.auth.service.m3service.m3impl;

import com.ctu.ictlearninghub.auth.dto.m3dto.BookmarkResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m3entity.Bookmark;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m3repo.BookmarkRepository;
import com.ctu.ictlearninghub.auth.service.m3service.BookmarkService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class BookmarkServiceImpl implements BookmarkService {
    private final BookmarkRepository bookmarkRepository;
    private final LearningMaterialRepository learningMaterialRepository;

    public BookmarkServiceImpl(
            BookmarkRepository bookmarkRepository,
            LearningMaterialRepository learningMaterialRepository) {
        this.bookmarkRepository = bookmarkRepository;
        this.learningMaterialRepository = learningMaterialRepository;
    }

    @Override
    public List<BookmarkResponse> getBookmarks(User currentUser) {
        return bookmarkRepository.findByUser_IdOrderByCreatedAtDesc(currentUser.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public BookmarkResponse addBookmark(Long materialId, User currentUser) {
        LearningMaterial material = findMaterial(materialId);
        validateMaterialAccess(currentUser, material);

        Optional<Bookmark> existing =
                bookmarkRepository.findByUser_IdAndMaterial_Id(currentUser.getId(), materialId);
        Bookmark bookmark = existing.orElseGet(() -> {
            Bookmark newBookmark = new Bookmark();
            newBookmark.setUser(currentUser);
            newBookmark.setMaterial(material);
            return bookmarkRepository.save(newBookmark);
        });

        return toResponse(bookmark);
    }

    @Override
    public void removeBookmark(Long materialId, User currentUser) {
        Bookmark bookmark = bookmarkRepository
                .findByUser_IdAndMaterial_Id(currentUser.getId(), materialId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        HttpStatus.NOT_FOUND.value(),
                        "Bookmark not found",
                        Collections.emptyMap()
                ));
        bookmarkRepository.delete(bookmark);
    }

    private LearningMaterial findMaterial(Long materialId) {
        return learningMaterialRepository.findByIdAndApprovedTrue(materialId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        HttpStatus.NOT_FOUND.value(),
                        "Learning material not found",
                        Collections.emptyMap()
                ));
    }

    private void validateMaterialAccess(User user, LearningMaterial material) {
        if (user == null
                || user.getRole() != Role.STUDENT
                || user.getYearLevel() == null
                || material.getSubject() == null
                || !user.getYearLevel().canAccess(material.getSubject().getYearLevel())) {
            throw new AccountNotVerifiedException(
                    HttpStatus.FORBIDDEN.value(),
                    "Student cannot access this learning material",
                    Collections.emptyMap()
            );
        }
    }

    private BookmarkResponse toResponse(Bookmark bookmark) {
        LearningMaterial material = bookmark.getMaterial();
        return new BookmarkResponse(
                bookmark.getCreatedAt(),
                bookmark.getId(),
                material.getTitle(),
                material.getId(),
                material.getSubject().getId(),
                material.getSubject().getTitle()
        );
    }
}
