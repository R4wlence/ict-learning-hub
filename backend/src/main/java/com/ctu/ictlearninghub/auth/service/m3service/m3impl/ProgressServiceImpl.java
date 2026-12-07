package com.ctu.ictlearninghub.auth.service.m3service.m3impl;

import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressResponse;
import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressUpdateRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m3entity.StudentProgress;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m3repo.StudentProgressRepository;
import com.ctu.ictlearninghub.auth.service.m3service.ProgressService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class ProgressServiceImpl implements ProgressService {
    private final StudentProgressRepository progressRepo;
    private final LearningMaterialRepository lmRepo;

    public ProgressServiceImpl(
            StudentProgressRepository progressRepo,
            LearningMaterialRepository lmRepo) {
        this.progressRepo = progressRepo;
        this.lmRepo = lmRepo;
    }

    @Override
    public ProgressResponse getMaterial(Long materialId, User currentUser){
        LearningMaterial material = findMaterial(materialId);
        validateMaterialAccess(currentUser, material);

        StudentProgress progress = findOrCreateProgress(currentUser, material);
        progress.setLastAccessedAt(LocalDateTime.now());
        progressRepo.save(progress);
        return toResponse(progress);
    }

    @Override
    public ProgressResponse updateReadingPosition(
            Long materialId,
            ProgressUpdateRequest request,
            User currentUser) {
        if (request == null
                || request.getLastPosition() == null
                || request.getLastPosition() < 0) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "lastPosition must be zero or greater",
                    Collections.emptyMap()
            );
        }

        LearningMaterial material = findMaterial(materialId);
        validateMaterialAccess(currentUser, material);

        StudentProgress progress = findOrCreateProgress(currentUser, material);
        progress.setLastPosition(request.getLastPosition());
        progress.setLastAccessedAt(LocalDateTime.now());
        progressRepo.save(progress);
        return toResponse(progress);
    }

    @Override
    public ProgressResponse markMaterialCompleted(Long materialId, User currentUser) {
        LearningMaterial material = findMaterial(materialId);
        validateMaterialAccess(currentUser, material);

        StudentProgress progress = findOrCreateProgress(currentUser, material);
        if (progress.getCompletedAt() == null) {
            progress.setCompletedAt(LocalDateTime.now());
        }
        progress.setLastAccessedAt(LocalDateTime.now());
        progressRepo.save(progress);
        return toResponse(progress);
    }

    @Override
    public List<ProgressResponse> getRecentlyAccessed(User currentUser) {
        return progressRepo.findByUser_IdOrderByLastAccessedAtDesc(currentUser.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private StudentProgress findOrCreateProgress(User user, LearningMaterial material){
        Optional<StudentProgress> existing = progressRepo.findByUser_IdAndMaterial_Id(user.getId(), material.getId());

        if(!existing.isEmpty()){
            return existing.get();
        }
            StudentProgress newProgress = new StudentProgress();

            newProgress.setUser(user);
            newProgress.setMaterial(material);
            progressRepo.save(newProgress);

        return newProgress;
    }

    private void validateMaterialAccess(User user, LearningMaterial material){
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

    private LearningMaterial findMaterial(Long materialId) {
        return lmRepo.findByIdAndApprovedTrue(materialId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        HttpStatus.NOT_FOUND.value(),
                        "Learning material not found",
                        Collections.emptyMap()
                ));
    }

    private ProgressResponse toResponse(StudentProgress progress) {
        LearningMaterial material = progress.getMaterial();
        return new ProgressResponse(
                progress.getCompletedAt() != null,
                progress.getCompletedAt(),
                progress.getId(),
                progress.getLastAccessedAt(),
                progress.getLastPosition(),
                material.getId(),
                material.getTitle(),
                material.getSubject().getId()
        );
    }
}
