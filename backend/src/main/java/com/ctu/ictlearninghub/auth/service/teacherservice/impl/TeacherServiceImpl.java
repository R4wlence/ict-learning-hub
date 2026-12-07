package com.ctu.ictlearninghub.auth.service.teacherservice.impl;

import com.ctu.ictlearninghub.auth.dto.m3dto.ProgressResponse;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherClassRequest;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherClassResponse;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherStudentProgressResponse;
import com.ctu.ictlearninghub.auth.dto.teacherdto.TeacherStudentResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m3entity.StudentProgress;
import com.ctu.ictlearninghub.auth.entity.teacherentity.TeacherClass;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m3repo.StudentProgressRepository;
import com.ctu.ictlearninghub.auth.repository.teacherrepo.TeacherClassRepository;
import com.ctu.ictlearninghub.auth.service.teacherservice.TeacherService;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class TeacherServiceImpl implements TeacherService {
    private final TeacherClassRepository classRepository;
    private final UserRepository userRepository;
    private final StudentProgressRepository progressRepository;

    public TeacherServiceImpl(TeacherClassRepository classRepository, UserRepository userRepository,
                              StudentProgressRepository progressRepository) {
        this.classRepository = classRepository;
        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
    }

    @Override
    @Transactional
    public TeacherClassResponse createClass(TeacherClassRequest request, User teacher) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new IllegalArgumentException(HttpStatus.BAD_REQUEST.value(), "A class name is required",
                    Collections.emptyMap());
        }
        TeacherClass teacherClass = new TeacherClass();
        teacherClass.setTeacher(teacher);
        teacherClass.setName(request.name().trim());
        teacherClass.setDescription(request.description());
        return toResponse(classRepository.save(teacherClass));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherClassResponse> getClasses(User teacher) {
        return classRepository.findByTeacher_IdOrderByCreatedAtDesc(teacher.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public TeacherClassResponse addStudent(Long classId, String studentId, User teacher) {
        TeacherClass teacherClass = findOwnedClass(classId, teacher);
        User student = findVerifiedStudent(studentId);
        boolean alreadyEnrolled = teacherClass.getStudents().stream()
                .anyMatch(existing -> existing.getId().equals(student.getId()));
        if (!alreadyEnrolled) {
            teacherClass.getStudents().add(student);
        }
        return toResponse(classRepository.save(teacherClass));
    }

    @Override
    @Transactional
    public TeacherClassResponse removeStudent(Long classId, String studentId, User teacher) {
        TeacherClass teacherClass = findOwnedClass(classId, teacher);
        boolean removed = teacherClass.getStudents().removeIf(student -> studentId.equals(student.getStudentId()));
        if (!removed) {
            throw studentNotFound();
        }
        return toResponse(classRepository.save(teacherClass));
    }

    @Override
    @Transactional(readOnly = true)
    public TeacherStudentProgressResponse getStudentProgress(Long classId, String studentId, User teacher) {
        TeacherClass teacherClass = findOwnedClass(classId, teacher);
        User student = teacherClass.getStudents().stream()
                .filter(member -> studentId.equals(member.getStudentId()))
                .findFirst()
                .orElseThrow(this::studentNotFound);
        List<ProgressResponse> progress = progressRepository
                .findByUser_IdOrderByLastAccessedAtDesc(student.getId()).stream()
                .map(this::toProgressResponse)
                .toList();
        return new TeacherStudentProgressResponse(student.getStudentId(), student.getFullName(), progress);
    }

    private TeacherClass findOwnedClass(Long classId, User teacher) {
        return classRepository.findByIdAndTeacher_Id(classId, teacher.getId())
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                        "Class not found", Collections.emptyMap()));
    }

    private User findVerifiedStudent(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException(HttpStatus.BAD_REQUEST.value(), "A student ID is required",
                    Collections.emptyMap());
        }
        return userRepository.findVerifiedStudentByStudentId(studentId.trim(), Role.STUDENT)
                .orElseThrow(this::studentNotFound);
    }

    private ResourceNotFoundException studentNotFound() {
        return new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                "Verified student not found in this class", Collections.emptyMap());
    }

    private TeacherClassResponse toResponse(TeacherClass teacherClass) {
        List<TeacherStudentResponse> students = teacherClass.getStudents().stream()
                .map(student -> new TeacherStudentResponse(student.getStudentId(), student.getFullName(), student.getEmail()))
                .toList();
        return new TeacherClassResponse(teacherClass.getId(), teacherClass.getName(), teacherClass.getDescription(),
                teacherClass.getCreatedAt(), students);
    }

    private ProgressResponse toProgressResponse(StudentProgress progress) {
        LearningMaterial material = progress.getMaterial();
        return new ProgressResponse(progress.getCompletedAt() != null, progress.getCompletedAt(), progress.getId(),
                progress.getLastAccessedAt(), progress.getLastPosition(), material.getId(), material.getTitle(),
                material.getSubject().getId());
    }
}
