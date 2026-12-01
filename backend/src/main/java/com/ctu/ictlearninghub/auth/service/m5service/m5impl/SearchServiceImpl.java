package com.ctu.ictlearninghub.auth.service.m5service.m5impl;

import com.ctu.ictlearninghub.auth.dto.m5dto.GlobalSearchResponse;
import com.ctu.ictlearninghub.auth.dto.m5dto.SearchResultResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.entity.m4entity.Quiz;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.repository.m3repo.StudentProgressRepository;
import com.ctu.ictlearninghub.auth.repository.m4repo.QuizRepository;
import com.ctu.ictlearninghub.auth.service.m5service.SearchService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@Service
public class SearchServiceImpl implements SearchService {
    private static final int RESULTS_PER_CATEGORY = 50;

    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final LearningMaterialRepository materialRepository;
    private final QuizRepository quizRepository;
    private final StudentProgressRepository progressRepository;

    public SearchServiceImpl(
            UserRepository userRepository,
            SubjectRepository subjectRepository,
            LearningMaterialRepository materialRepository,
            QuizRepository quizRepository,
            StudentProgressRepository progressRepository) {
        this.userRepository = userRepository;
        this.subjectRepository = subjectRepository;
        this.materialRepository = materialRepository;
        this.quizRepository = quizRepository;
        this.progressRepository = progressRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public GlobalSearchResponse searchResources(
            String query,
            YearLevel filterYear,
            String category,
            String studentEmail) {
        if (query == null || query.isBlank() || query.trim().length() > 100) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Search query must contain between 1 and 100 characters",
                    Collections.emptyMap()
            );
        }

        User user = userRepository.findByEmailIgnoreCase(studentEmail == null ? "" : studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException(
                        HttpStatus.NOT_FOUND.value(),
                        "User not found",
                        Collections.emptyMap()
                ));
        String normalizedCategory = normalizeCategory(category);
        List<YearLevel> levels = resolveAllowedYearLevels(user, filterYear);
        String searchTerm = query.trim();
        PageRequest resultLimit = PageRequest.of(0, RESULTS_PER_CATEGORY);
        List<SearchResultResponse> results = new ArrayList<>();

        if (normalizedCategory.equals("all") || normalizedCategory.equals("subject")) {
            for (Subject subject : subjectRepository.searchAccessible(searchTerm, levels, resultLimit)) {
                results.add(new SearchResultResponse(
                        "subject",
                        subject.getId(),
                        subject.getTitle(),
                        subject.getDescription(),
                        subject.getId(),
                        subject.getTitle(),
                        subject.getYearLevel(),
                        false
                ));
            }
        }

        if (normalizedCategory.equals("all") || normalizedCategory.equals("material")) {
            for (LearningMaterial material :
                    materialRepository.searchAccessible(searchTerm, levels, resultLimit)) {
                Subject subject = material.getSubject();
                results.add(new SearchResultResponse(
                        "material",
                        material.getId(),
                        material.getTitle(),
                        summarize(material.getContentBody()),
                        subject.getId(),
                        subject.getTitle(),
                        subject.getYearLevel(),
                        progressRepository.existsByUser_IdAndMaterial_IdAndCompletedAtIsNotNull(
                                user.getId(), material.getId())
                ));
            }
        }

        if (normalizedCategory.equals("all") || normalizedCategory.equals("quiz")) {
            for (Quiz quiz : quizRepository.searchAccessible(searchTerm, levels, resultLimit)) {
                Subject subject = quiz.getSubject();
                results.add(new SearchResultResponse(
                        "quiz",
                        quiz.getId(),
                        quiz.getTitle(),
                        quiz.getDescription(),
                        subject.getId(),
                        subject.getTitle(),
                        subject.getYearLevel(),
                        false
                ));
            }
        }

        return new GlobalSearchResponse(searchTerm, results);
    }

    private List<YearLevel> resolveAllowedYearLevels(User user, YearLevel filterYear) {
        if (user.getRole() == Role.ADMIN) {
            return filterYear == null ? List.of(YearLevel.values()) : List.of(filterYear);
        }
        if (user.getYearLevel() == null) {
            throw forbidden("A year level is required to search learning resources");
        }
        if (filterYear != null) {
            if (!user.getYearLevel().canAccess(filterYear)) {
                throw forbidden("You cannot search resources above your year level");
            }
            return List.of(filterYear);
        }
        return YearLevel.levelsThrough(user.getYearLevel());
    }

    private String normalizeCategory(String category) {
        if (category == null || category.isBlank()) {
            return "all";
        }
        String normalized = category.trim().toLowerCase(Locale.ROOT);
        if (normalized.equals("learning-material") || normalized.equals("learning_material")) {
            normalized = "material";
        }
        if (!List.of("all", "subject", "material", "quiz").contains(normalized)) {
            throw new IllegalArgumentException(
                    HttpStatus.BAD_REQUEST.value(),
                    "Category must be all, subject, material, or quiz",
                    Collections.emptyMap()
            );
        }
        return normalized;
    }

    private String summarize(String value) {
        if (value == null || value.length() <= 300) {
            return value;
        }
        return value.substring(0, 297) + "...";
    }

    private AccountNotVerifiedException forbidden(String message) {
        return new AccountNotVerifiedException(
                HttpStatus.FORBIDDEN.value(),
                message,
                Collections.emptyMap()
        );
    }
}
