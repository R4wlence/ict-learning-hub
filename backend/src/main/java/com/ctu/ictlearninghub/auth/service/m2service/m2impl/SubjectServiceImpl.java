package com.ctu.ictlearninghub.auth.service.m2service.m2impl;

import com.ctu.ictlearninghub.auth.dto.m2dto.SubjectRequest;
import com.ctu.ictlearninghub.auth.dto.m2dto.SubjectResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.service.authservice.SubjectService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubjectServiceImpl implements SubjectService {
    private final SubjectRepository subjectRepository;
    private final LearningMaterialRepository learningMaterialRepository;

    public SubjectServiceImpl(
            SubjectRepository subjectRepository,
            LearningMaterialRepository learningMaterialRepository
    ){
        this.subjectRepository = subjectRepository;
        this.learningMaterialRepository = learningMaterialRepository;
    }
    @Override
    public List<SubjectResponse> getAccessibleSubjects(User currentUser){
        YearLevel currentUserYearLevel = currentUser.getYearLevel();

        List<Subject> subjectList = subjectRepository
                .findByYearLevelInOrderByYearLevelAscCodeAsc(
                        YearLevel.levelsThrough(currentUserYearLevel));

        List<SubjectResponse> list = new ArrayList<>();

        for(Subject subject : subjectList){
            long materialCount = learningMaterialRepository.countBySubject_Id(subject.getId());
            SubjectResponse subjectResponse = new SubjectResponse(
                    subject.getId(),
                    subject.getCode(),
                    subject.getDescription(),
                    materialCount,
                    subject.getTitle(),
                    subject.getYearLevel()
            );
            list.add(subjectResponse);
        }

        return list;
    }

    @Override
    public SubjectResponse getSubject(Long id, User currentUser){
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        HttpStatus.NOT_FOUND.value(),
                        "Subject not found",
                        java.util.Collections.emptyMap()
                ));

        if (!currentUser.getYearLevel().canAccess(subject.getYearLevel())) {
            throw new AccountNotVerifiedException(
                    HttpStatus.FORBIDDEN.value(),
                    "Student " + currentUser.getFullName() + " cannot access this subject",
                    java.util.Collections.emptyMap()
            );
        }

        long materialCount = learningMaterialRepository.countBySubject_Id(subject.getId());
        return new SubjectResponse(
                subject.getId(),
                subject.getCode(),
                subject.getDescription(),
                materialCount,
                subject.getTitle(),
                subject.getYearLevel()
        );
    }

    @Override
    public SubjectResponse createSubject(Long id, SubjectRequest request){
        validateRequest(request);

        String code = request.getCode().trim();
        if (subjectRepository.existsByCodeIgnoreCase(code)) {
            throw new IllegalArgumentException(
                    HttpStatus.CONFLICT.value(),
                    "A subject with that code already exists",
                    Collections.emptyMap()
            );
        }

        Subject subject = new Subject();
        subject.setCode(code);
        subject.setTitle(request.getTitle().trim());
        subject.setDescription(request.getDescription());
        subject.setYearLevel(request.getYearLevel());

        return toResponse(subjectRepository.save(subject));
    }

    @Override
    public SubjectResponse updateSubject(Long id, SubjectRequest request){
        validateRequest(request);

        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> subjectNotFound());

        String code = request.getCode().trim();
        if (subjectRepository.existsByCodeIgnoreCase(code)
                && !subject.getCode().equalsIgnoreCase(code)) {
            throw new IllegalArgumentException(
                    HttpStatus.CONFLICT.value(),
                    "A subject with that code already exists",
                    Collections.emptyMap()
            );
        }

        subject.setCode(code);
        subject.setTitle(request.getTitle().trim());
        subject.setDescription(request.getDescription());
        subject.setYearLevel(request.getYearLevel());

        return toResponse(subjectRepository.save(subject));
    }

    @Override
    @Transactional
    public void deleteSubject(Long id){
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> subjectNotFound());
        learningMaterialRepository.deleteAllBySubject(subject);
        subjectRepository.delete(subject);
    }

    private SubjectResponse toResponse(Subject subject) {
        long materialCount = learningMaterialRepository.countBySubject_Id(subject.getId());
        return new SubjectResponse(
                subject.getId(),
                subject.getCode(),
                subject.getDescription(),
                materialCount,
                subject.getTitle(),
                subject.getYearLevel()
        );
    }

    private void validateRequest(SubjectRequest request) {
        if (request == null
                || request.getCode() == null
                || request.getCode().isBlank()
                || request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getYearLevel() == null) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Code, title, and year level are required",
                    Collections.emptyMap()
            );
        }
    }

    private ResourceNotFoundException subjectNotFound() {
        return new ResourceNotFoundException(
                HttpStatus.NOT_FOUND.value(),
                "Subject not found",
                Collections.emptyMap()
        );
    }

}
