package com.ctu.ictlearninghub.auth.controller;

import com.ctu.ictlearninghub.auth.dto.m4dto.QuizAdminResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizAttemptSummaryResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizDetailResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizResultResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSubmitRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSummaryResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.service.m4service.QuizService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
public class QuizController {
    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<QuizAdminResponse> createQuiz(@RequestBody QuizRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(quizService.createQuiz(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{quizId}")
    public QuizAdminResponse updateQuiz(
            @PathVariable long quizId,
            @RequestBody QuizRequest request) {
        return quizService.updateQuiz(quizId, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{quizId}")
    public ResponseEntity<Void> deleteQuiz(@PathVariable long quizId) {
        quizService.deleteQuiz(quizId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/{quizId}")
    public QuizAdminResponse getQuizForAdmin(@PathVariable long quizId) {
        return quizService.getQuizForAdmin(quizId);
    }

    @GetMapping("/subject/{subjectId}")
    public List<QuizSummaryResponse> getQuizzesBySubject(
            @PathVariable long subjectId,
            @AuthenticationPrincipal User currentUser) {
        return quizService.getQuizzesBySubject(subjectId, currentUser.getEmail());
    }

    @GetMapping("/material/{materialId}")
    public List<QuizSummaryResponse> getQuizzesByMaterial(
            @PathVariable long materialId,
            @AuthenticationPrincipal User currentUser) {
        return quizService.getQuizzesByMaterial(materialId, currentUser.getEmail());
    }

    @GetMapping("/{quizId}")
    public QuizDetailResponse getQuizForStudent(
            @PathVariable long quizId,
            @AuthenticationPrincipal User currentUser) {
        return quizService.getQuizForStudent(quizId, currentUser.getEmail());
    }

    @PostMapping("/{quizId}/attempts")
    public QuizResultResponse submitQuiz(
            @PathVariable long quizId,
            @RequestBody QuizSubmitRequest request,
            @AuthenticationPrincipal User currentUser) {
        return quizService.submitQuizAttempt(quizId, request, currentUser.getEmail());
    }

    @GetMapping("/{quizId}/attempts")
    public List<QuizAttemptSummaryResponse> getAttemptHistory(
            @PathVariable long quizId,
            @AuthenticationPrincipal User currentUser) {
        return quizService.getAttemptHistory(quizId, currentUser.getEmail());
    }

    @GetMapping("/attempts/{attemptId}")
    public QuizResultResponse getAttemptReview(
            @PathVariable long attemptId,
            @AuthenticationPrincipal User currentUser) {
        return quizService.getAttemptReview(attemptId, currentUser.getEmail());
    }
}
