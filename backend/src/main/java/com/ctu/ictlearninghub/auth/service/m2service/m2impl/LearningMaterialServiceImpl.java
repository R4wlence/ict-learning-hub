package com.ctu.ictlearninghub.auth.service.m2service.m2impl;

import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialRequest;
import com.ctu.ictlearninghub.auth.dto.m2dto.MaterialResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.service.authservice.LearningMaterialService;
import com.ctu.ictlearninghub.auth.service.m7service.NotificationService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.nio.file.InvalidPathException;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;

@Service
public class LearningMaterialServiceImpl implements LearningMaterialService {
    private final LearningMaterialRepository lmRepo;
    private final SubjectRepository subRepo;
    private final NotificationService notificationService;

    public LearningMaterialServiceImpl(LearningMaterialRepository lmRepo, SubjectRepository subRepo,
                                       NotificationService notificationService) {
        this.lmRepo = lmRepo;
        this.subRepo = subRepo;
        this.notificationService = notificationService;
    }

    @Override
    public List<MaterialResponse> getMaterialsBySubject(Long subjectId, User currentUser){
        Subject subject = subRepo.findById(subjectId)
                .orElseThrow(this::subjectNotFound);
        validateSubjectAccess(currentUser, subject);

        List<LearningMaterial> materials = lmRepo.findBySubjectIdAndApprovedTrueOrderByOrderIndexAsc(subjectId);
        return materials.stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public MaterialResponse getMaterialById(Long id, User currentUser) {
        LearningMaterial material = findApprovedMaterial(id);
        validateSubjectAccess(currentUser, material.getSubject());
        return toResponse(material);
    }

    @Override
    @Transactional
    public MaterialResponse createMaterial(MaterialRequest request) {
        validateRequest(request);

        Subject subject = subRepo.findById(request.getSubjectId())
                .orElseThrow(this::subjectNotFound);

        LearningMaterial material = new LearningMaterial();
        material.setSubject(subject);
        material.setTitle(request.getTitle().trim());
        material.setContentBody(request.getContentBody());
        material.setFileUrl(request.getFileUrl().trim());
        material.setAllowDownload(request.isAllowDownload());
        material.setOrderIndex(request.getOrderIndex());
        material.setApproved(true);

        LearningMaterial saved = lmRepo.save(material);
        notificationService.notifyNewMaterial(saved);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public MaterialResponse submitMaterial(MaterialRequest request, User teacher) {
        validateRequest(request);
        if (teacher == null || teacher.getRole() != Role.TEACHER) {
            throw new AccountNotVerifiedException(HttpStatus.FORBIDDEN.value(),
                    "Only teachers can submit learning materials", Collections.emptyMap());
        }
        Subject subject = subRepo.findById(request.getSubjectId())
                .orElseThrow(this::subjectNotFound);
        LearningMaterial material = new LearningMaterial();
        material.setSubject(subject);
        material.setTitle(request.getTitle().trim());
        material.setContentBody(request.getContentBody());
        material.setFileUrl(request.getFileUrl().trim());
        material.setAllowDownload(request.isAllowDownload());
        material.setOrderIndex(request.getOrderIndex());
        material.setCreatedBy(teacher);
        material.setApproved(false);
        return toResponse(lmRepo.save(material));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialResponse> getPendingMaterials() {
        return lmRepo.findByApprovedFalseOrderByCreatedAtAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MaterialResponse> getSubmittedMaterials(User teacher) {
        return lmRepo.findByCreatedBy_IdOrderByCreatedAtDesc(teacher.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public MaterialResponse approveMaterial(Long id) {
        LearningMaterial material = lmRepo.findById(id)
                .filter(candidate -> !candidate.isApproved())
                .orElseThrow(this::materialNotFound);
        material.setApproved(true);
        LearningMaterial approvedMaterial = lmRepo.save(material);
        notificationService.notifyNewMaterial(approvedMaterial);
        return toResponse(approvedMaterial);
    }

    @Override
    @Transactional
    public void rejectPendingMaterial(Long id) {
        LearningMaterial material = lmRepo.findById(id)
                .filter(candidate -> !candidate.isApproved())
                .orElseThrow(this::materialNotFound);
        lmRepo.delete(material);
    }

    @Override
    public MaterialResponse updateMaterial(Long id, MaterialRequest request) {
        validateRequest(request);

        LearningMaterial material = findMaterial(id);
        Subject subject = subRepo.findById(request.getSubjectId())
                .orElseThrow(this::subjectNotFound);

        material.setSubject(subject);
        material.setTitle(request.getTitle().trim());
        material.setContentBody(request.getContentBody());
        material.setFileUrl(request.getFileUrl().trim());
        material.setAllowDownload(request.isAllowDownload());
        material.setOrderIndex(request.getOrderIndex());

        return toResponse(lmRepo.save(material));
    }

    @Override
    public void deleteMaterial(Long id) {
        LearningMaterial material = findApprovedMaterial(id);
        lmRepo.delete(material);
    }

    @Override
    public Resource getDownloadableFile(Long id, User currentUser) {
        LearningMaterial material = findApprovedMaterial(id);
        validateSubjectAccess(currentUser, material.getSubject());

        if (!material.isAllowDownload()) {
            throw new AccountNotVerifiedException(
                    HttpStatus.FORBIDDEN.value(),
                    "Downloads are not allowed for this learning material",
                    Collections.emptyMap()
            );
        }

        try {
            URI uri = toUri(material.getFileUrl());
            UrlResource resource = new UrlResource(uri);
            if (!resource.exists() || !resource.isReadable()) {
                throw materialNotFound();
            }
            return resource;
        } catch (java.net.MalformedURLException ex) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Invalid learning material file URL",
                    Collections.emptyMap()
            );
        } catch (InvalidPathException ex) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Invalid learning material file path",
                    Collections.emptyMap()
            );
        }
    }

    private URI toUri(String fileUrl) {
        String value = fileUrl.trim();
        try {
            URI uri = URI.create(value);
            if (uri.isAbsolute()) {
                return uri;
            }
        } catch (IllegalArgumentException ignored) {
        }
        return Paths.get(value).normalize().toAbsolutePath().toUri();
    }

    private LearningMaterial findMaterial(Long id) {
        return lmRepo.findById(id)
                .orElseThrow(this::materialNotFound);
    }

    private LearningMaterial findApprovedMaterial(Long id) {
        return lmRepo.findByIdAndApprovedTrue(id)
                .orElseThrow(this::materialNotFound);
    }

    private void validateSubjectAccess(User currentUser, Subject subject) {
        if (currentUser == null
                || (currentUser.getRole() == Role.STUDENT
                && (currentUser.getYearLevel() == null
                || !currentUser.getYearLevel().canAccess(subject.getYearLevel())))) {
            throw new AccountNotVerifiedException(
                    HttpStatus.FORBIDDEN.value(),
                    "Student cannot access this subject",
                    Collections.emptyMap()
            );
        }
    }

    private void validateRequest(MaterialRequest request) {
        if (request == null
                || request.getSubjectId() == null
                || request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getFileUrl() == null
                || request.getFileUrl().isBlank()
                || request.getOrderIndex() == null
                || request.getOrderIndex() < 0) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Subject, title, file URL, and a non-negative order index are required",
                    Collections.emptyMap()
            );
        }
    }

    private MaterialResponse toResponse(LearningMaterial material) {
        return new MaterialResponse(
                material.isAllowDownload(),
                material.getContentBody(),
                material.getCreatedAt(),
                material.getFileUrl(),
                material.getId(),
                material.getOrderIndex(),
                material.getSubject().getId(),
                material.getTitle(),
                material.isApproved(),
                material.getCreatedBy() == null ? null : material.getCreatedBy().getId(),
                material.getCreatedBy() == null ? null : material.getCreatedBy().getFullName()
        );
    }

    private ResourceNotFoundException subjectNotFound() {
        return new ResourceNotFoundException(
                HttpStatus.NOT_FOUND.value(),
                "Subject not found",
                Collections.emptyMap()
        );
    }

    private ResourceNotFoundException materialNotFound() {
        return new ResourceNotFoundException(
                HttpStatus.NOT_FOUND.value(),
                "Learning material not found",
                Collections.emptyMap()
        );
    }
}
