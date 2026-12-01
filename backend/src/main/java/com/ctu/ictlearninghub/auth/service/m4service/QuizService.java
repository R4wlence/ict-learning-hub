package com.ctu.ictlearninghub.auth.service.m4service;

import com.ctu.ictlearninghub.auth.dto.m4dto.QuizAdminResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizAttemptSummaryResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizDetailResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizResultResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSummaryResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSubmitRequest;

import java.util.List;

public interface QuizService {
    QuizAdminResponse createQuiz(QuizRequest request);
    QuizAdminResponse updateQuiz(long quizId, QuizRequest request);
    void deleteQuiz(long quizId);
    QuizAdminResponse getQuizForAdmin(long quizId);
    List<QuizSummaryResponse> getQuizzesBySubject(long subjectId, String email);
    List<QuizSummaryResponse> getQuizzesByMaterial(long materialId, String email);
    QuizDetailResponse getQuizForStudent(long quizId, String email);
    QuizResultResponse submitQuizAttempt(long quizId, QuizSubmitRequest request, String email);
    List<QuizAttemptSummaryResponse> getAttemptHistory(long quizId, String email);
    QuizResultResponse getAttemptReview(long attemptId, String email);
}
