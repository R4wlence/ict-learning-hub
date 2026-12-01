package com.ctu.ictlearninghub.auth.service.m4service.m4impl;

import com.ctu.ictlearninghub.auth.dto.m4dto.QuizAdminResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizAnswerResultResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizAttemptSummaryResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizDetailResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizOptionRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizOptionResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizQuestionRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizQuestionResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizResultResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSubmitAnswerRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSubmitRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSummaryResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.entity.m4entity.Quiz;
import com.ctu.ictlearninghub.auth.entity.m4entity.QuizAttempt;
import com.ctu.ictlearninghub.auth.entity.m4entity.QuizAttemptAnswer;
import com.ctu.ictlearninghub.auth.entity.m4entity.QuizOption;
import com.ctu.ictlearninghub.auth.entity.m4entity.QuizQuestion;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.repository.m4repo.QuizAttemptAnswerRepository;
import com.ctu.ictlearninghub.auth.repository.m4repo.QuizAttemptRepository;
import com.ctu.ictlearninghub.auth.repository.m4repo.QuizOptionRepository;
import com.ctu.ictlearninghub.auth.repository.m4repo.QuizQuestionRepository;
import com.ctu.ictlearninghub.auth.repository.m4repo.QuizRepository;
import com.ctu.ictlearninghub.auth.service.m4service.QuizService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class QuizServiceImpl implements QuizService {
    private final QuizRepository quizRepository;
    private final QuizQuestionRepository questionRepository;
    private final QuizOptionRepository optionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final QuizAttemptAnswerRepository answerRepository;
    private final SubjectRepository subjectRepository;
    private final LearningMaterialRepository materialRepository;
    private final UserRepository userRepository;

    public QuizServiceImpl(
            QuizRepository quizRepository,
            QuizQuestionRepository questionRepository,
            QuizOptionRepository optionRepository,
            QuizAttemptRepository attemptRepository,
            QuizAttemptAnswerRepository answerRepository,
            SubjectRepository subjectRepository,
            LearningMaterialRepository materialRepository,
            UserRepository userRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
        this.subjectRepository = subjectRepository;
        this.materialRepository = materialRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public QuizAdminResponse createQuiz(QuizRequest request) {
        validateQuizRequest(request);
        Subject subject = findSubject(request.getSubjectId());
        LearningMaterial material = findAndValidateMaterial(request.getLearningMaterialId(), subject);

        Quiz quiz = new Quiz();
        applyQuizFields(quiz, request, subject, material, true);
        quiz.setQuestions(buildQuestions(request.getQuestions()));
        validateCanPublish(quiz);

        return toAdminResponse(quizRepository.save(quiz));
    }

    @Override
    @Transactional
    public QuizAdminResponse updateQuiz(long quizId, QuizRequest request) {
        validateQuizRequest(request);
        Quiz quiz = findQuiz(quizId);
        Subject subject = findSubject(request.getSubjectId());
        LearningMaterial material = findAndValidateMaterial(request.getLearningMaterialId(), subject);

        if (request.getQuestions() != null
                && attemptRepository.countByQuiz_Id(quizId) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Quiz questions cannot be changed after students have attempted this quiz"
            );
        }

        applyQuizFields(quiz, request, subject, material, false);
        if (request.getQuestions() != null) {
            quiz.setQuestions(buildQuestions(request.getQuestions()));
        }
        validateCanPublish(quiz);
        return toAdminResponse(quizRepository.save(quiz));
    }

    @Override
    @Transactional
    public void deleteQuiz(long quizId) {
        Quiz quiz = findQuiz(quizId);
        if (attemptRepository.countByQuiz_Id(quizId) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A quiz with submitted attempts cannot be deleted"
            );
        }
        quizRepository.delete(quiz);
    }

    @Override
    @Transactional(readOnly = true)
    public QuizAdminResponse getQuizForAdmin(long quizId) {
        return toAdminResponse(findQuiz(quizId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizSummaryResponse> getQuizzesBySubject(long subjectId, String email) {
        Subject subject = findSubject(subjectId);
        validateYearLevelAccess(findUser(email), subject);
        return quizRepository.findBySubject_IdAndPublishedTrueOrderByIdAsc(subjectId)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizSummaryResponse> getQuizzesByMaterial(long materialId, String email) {
        LearningMaterial material = findMaterial(materialId);
        validateYearLevelAccess(findUser(email), material.getSubject());
        return quizRepository.findByLearningMaterial_IdAndPublishedTrueOrderByIdAsc(materialId)
                .stream()
                .map(this::toSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public QuizDetailResponse getQuizForStudent(long quizId, String email) {
        User user = findUser(email);
        Quiz quiz = findPublishedQuiz(quizId);
        validateYearLevelAccess(user, quiz.getSubject());
        return toStudentDetail(quiz);
    }

    @Override
    @Transactional
    public QuizResultResponse submitQuizAttempt(
            long quizId,
            QuizSubmitRequest request,
            String email) {
        if (request == null) {
            throw badRequest("Quiz answers are required");
        }

        User user = findUser(email);
        Quiz quiz = findPublishedQuiz(quizId);
        validateYearLevelAccess(user, quiz.getSubject());

        List<QuizQuestion> questions =
                questionRepository.findByQuiz_IdAndActiveTrueOrderByOrderIndexAsc(quizId);
        if (questions.isEmpty()) {
            throw badRequest("This quiz has no active questions");
        }

        Map<Long, QuizSubmitAnswerRequest> submittedAnswers = new HashMap<>();
        if (request.getAnswers() != null) {
            for (QuizSubmitAnswerRequest answer : request.getAnswers()) {
                if (answer == null || answer.getQuestionId() == null) {
                    throw badRequest("Each answer must identify a question");
                }
                if (submittedAnswers.putIfAbsent(answer.getQuestionId(), answer) != null) {
                    throw badRequest("A question can only be answered once");
                }
            }
        }

        Set<Long> activeQuestionIds = new HashSet<>();
        questions.forEach(question -> activeQuestionIds.add(question.getId()));
        if (!activeQuestionIds.containsAll(submittedAnswers.keySet())) {
            throw badRequest("The submission contains a question outside this quiz");
        }

        int totalPoints = 0;
        int score = 0;
        QuizAttempt attempt = new QuizAttempt();
        attempt.setQuiz(quiz);
        attempt.setUser(user);
        attempt.setAttemptNumber(attemptRepository.countByUser_IdAndQuiz_Id(user.getId(), quizId) + 1);
        attempt.setSubmittedAt(LocalDateTime.now());

        for (QuizQuestion question : questions) {
            List<QuizOption> activeOptions =
                    optionRepository.findByQuestion_IdAndActiveTrueOrderByIdAsc(question.getId());
            List<QuizOption> correctOptions = activeOptions.stream()
                    .filter(QuizOption::isCorrect)
                    .toList();
            if (correctOptions.size() != 1) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "A published quiz question must have exactly one correct active option"
                );
            }

            QuizOption correctOption = correctOptions.get(0);
            QuizSubmitAnswerRequest submitted = submittedAnswers.get(question.getId());
            QuizOption selectedOption = submitted == null || submitted.getSelectedOptionId() == null
                    ? null
                    : activeOptions.stream()
                            .filter(option -> option.getId().equals(submitted.getSelectedOptionId()))
                            .findFirst()
                            .orElseThrow(() -> badRequest("Selected option does not belong to its question"));

            boolean correct = selectedOption != null && selectedOption.isCorrect();
            int earned = correct ? question.getPoints() : 0;
            totalPoints += question.getPoints();
            score += earned;

            QuizAttemptAnswer answer = new QuizAttemptAnswer();
            answer.setQuestion(question);
            answer.setSelectedOption(selectedOption);
            answer.setQuestionTextSnapshot(question.getQuestionText());
            answer.setSelectedOptionTextSnapshot(
                    selectedOption == null ? null : selectedOption.getOptionText());
            answer.setCorrectOptionTextSnapshot(correctOption.getOptionText());
            answer.setExplanationSnapshot(question.getExplanation());
            answer.setPointsEarned(earned);
            answer.setCorrect(correct);
            attempt.addAnswer(answer);
        }

        double percentage = totalPoints == 0 ? 0.0 : score * 100.0 / totalPoints;
        percentage = Math.round(percentage * 100.0) / 100.0;
        attempt.setScore(score);
        attempt.setTotalPoints(totalPoints);
        attempt.setPercentage(percentage);
        attempt.setPassed(percentage >= quiz.getPassingPercentage());

        return toResult(attemptRepository.save(attempt));
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAttemptSummaryResponse> getAttemptHistory(long quizId, String email) {
        User user = findUser(email);
        Quiz quiz = findQuiz(quizId);
        validateYearLevelAccess(user, quiz.getSubject());
        return attemptRepository
                .findByUser_IdAndQuiz_IdOrderByAttemptNumberDesc(user.getId(), quizId)
                .stream()
                .map(attempt -> new QuizAttemptSummaryResponse(
                        attempt.getId(),
                        attempt.getAttemptNumber(),
                        attempt.getScore(),
                        attempt.getTotalPoints(),
                        attempt.getPercentage(),
                        attempt.isPassed(),
                        attempt.getSubmittedAt()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public QuizResultResponse getAttemptReview(long attemptId, String email) {
        User user = findUser(email);
        QuizAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> notFound("Quiz attempt not found"));
        if (!attempt.getUser().getId().equals(user.getId())) {
            throw new AccountNotVerifiedException(
                    HttpStatus.FORBIDDEN.value(),
                    "You cannot access another student's quiz attempt",
                    Collections.emptyMap()
            );
        }
        List<QuizAttemptAnswer> answers =
                answerRepository.findByAttempt_IdOrderByIdAsc(attemptId);
        return toResult(attempt, answers);
    }

    private void applyQuizFields(
            Quiz quiz,
            QuizRequest request,
            Subject subject,
            LearningMaterial material,
            boolean creating) {
        quiz.setSubject(subject);
        quiz.setLearningMaterial(material);
        quiz.setTitle(request.getTitle().trim());
        quiz.setDescription(request.getDescription());
        if (request.getPassingPercentage() != null) {
            quiz.setPassingPercentage(request.getPassingPercentage());
        } else if (creating) {
            quiz.setPassingPercentage(70);
        }
        if (request.getPublished() != null) {
            quiz.setPublished(request.getPublished());
        } else if (creating) {
            quiz.setPublished(false);
        }
    }

    private List<QuizQuestion> buildQuestions(List<QuizQuestionRequest> requests) {
        if (requests == null) {
            return List.of();
        }
        List<QuizQuestion> questions = new ArrayList<>();
        for (int questionIndex = 0; questionIndex < requests.size(); questionIndex++) {
            QuizQuestionRequest request = requests.get(questionIndex);
            if (request == null
                    || request.getQuestionText() == null
                    || request.getQuestionText().isBlank()) {
                throw badRequest("Every quiz question must include question text");
            }

            QuizQuestion question = new QuizQuestion();
            question.setQuestionText(request.getQuestionText().trim());
            question.setExplanation(request.getExplanation());
            question.setOrderIndex(request.getOrderIndex() == null
                    ? questionIndex
                    : request.getOrderIndex());
            question.setPoints(request.getPoints() == null ? 1 : request.getPoints());
            question.setActive(request.getActive() == null || request.getActive());

            List<QuizOptionRequest> optionRequests = request.getOptions();
            if (optionRequests != null) {
                for (QuizOptionRequest optionRequest : optionRequests) {
                    if (optionRequest == null
                            || optionRequest.getOptionText() == null
                            || optionRequest.getOptionText().isBlank()
                            || optionRequest.getCorrect() == null) {
                        throw badRequest("Every quiz option requires text and a correct flag");
                    }
                    QuizOption option = new QuizOption();
                    option.setOptionText(optionRequest.getOptionText().trim());
                    option.setCorrect(optionRequest.getCorrect());
                    option.setActive(optionRequest.getActive() == null || optionRequest.getActive());
                    question.addOption(option);
                }
            }
            questions.add(question);
        }
        return questions;
    }

    private void validateQuizRequest(QuizRequest request) {
        if (request == null
                || request.getSubjectId() == null
                || request.getTitle() == null
                || request.getTitle().isBlank()
                || request.getTitle().trim().length() > 150
                || (request.getPassingPercentage() != null
                    && (request.getPassingPercentage() < 0 || request.getPassingPercentage() > 100))) {
            throw badRequest("Subject, title, and a passing percentage from 0 to 100 are required");
        }
        if (request.getQuestions() != null) {
            validateQuestionRequests(request.getQuestions());
        }
    }

    private void validateQuestionRequests(List<QuizQuestionRequest> questions) {
        for (QuizQuestionRequest question : questions) {
            if (question == null) {
                throw badRequest("Quiz questions cannot be null");
            }
            int points = question.getPoints() == null ? 1 : question.getPoints();
            int orderIndex = question.getOrderIndex() == null ? 0 : question.getOrderIndex();
            if (points <= 0 || orderIndex < 0) {
                throw badRequest("Question points must be positive and order index cannot be negative");
            }

            boolean activeQuestion = question.getActive() == null || question.getActive();
            List<QuizOptionRequest> options = question.getOptions() == null
                    ? List.of()
                    : question.getOptions();
            int activeCount = 0;
            int correctCount = 0;
            for (QuizOptionRequest option : options) {
                if (option == null
                        || option.getOptionText() == null
                        || option.getOptionText().isBlank()
                        || option.getCorrect() == null) {
                    throw badRequest("Every quiz option requires text and a correct flag");
                }
                if (option.getActive() == null || option.getActive()) {
                    activeCount++;
                    if (option.getCorrect()) {
                        correctCount++;
                    }
                }
            }
            if (activeQuestion && (activeCount < 2 || correctCount != 1)) {
                throw badRequest("Each active question requires at least two active options and exactly one correct option");
            }
        }
    }

    private void validateCanPublish(Quiz quiz) {
        if (!quiz.isPublished()) {
            return;
        }
        List<QuizQuestion> activeQuestions = quiz.getQuestions().stream()
                .filter(QuizQuestion::isActive)
                .toList();
        if (activeQuestions.isEmpty()) {
            throw badRequest("A published quiz must contain at least one active question");
        }
        for (QuizQuestion question : activeQuestions) {
            long activeOptions = question.getOptions().stream()
                    .filter(QuizOption::isActive)
                    .count();
            long correctOptions = question.getOptions().stream()
                    .filter(QuizOption::isActive)
                    .filter(QuizOption::isCorrect)
                    .count();
            if (activeOptions < 2 || correctOptions != 1) {
                throw badRequest("Each active question must have at least two active options and exactly one correct option");
            }
        }
    }

    private LearningMaterial findAndValidateMaterial(Long materialId, Subject subject) {
        if (materialId == null) {
            return null;
        }
        LearningMaterial material = findMaterial(materialId);
        if (material.getSubject() == null || !material.getSubject().getId().equals(subject.getId())) {
            throw badRequest("The learning material must belong to the selected subject");
        }
        return material;
    }

    private User findUser(String email) {
        if (email == null || email.isBlank()) {
            throw notFound("User not found");
        }
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> notFound("User not found"));
    }

    private Subject findSubject(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> notFound("Subject not found"));
    }

    private LearningMaterial findMaterial(Long id) {
        return materialRepository.findById(id)
                .orElseThrow(() -> notFound("Learning material not found"));
    }

    private Quiz findQuiz(long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> notFound("Quiz not found"));
    }

    private Quiz findPublishedQuiz(long id) {
        Quiz quiz = findQuiz(id);
        if (!quiz.isPublished()) {
            throw notFound("Quiz not found");
        }
        return quiz;
    }

    private void validateYearLevelAccess(User user, Subject subject) {
        if (user.getRole() != Role.ADMIN
                && (subject.getYearLevel() == null
                    || user.getYearLevel() == null
                    || !user.getYearLevel().canAccess(subject.getYearLevel()))) {
            throw new AccountNotVerifiedException(
                    HttpStatus.FORBIDDEN.value(),
                    "Student cannot access quizzes for this subject",
                    Collections.emptyMap()
            );
        }
    }

    private QuizSummaryResponse toSummary(Quiz quiz) {
        int activeQuestionCount = questionRepository
                .findByQuiz_IdAndActiveTrueOrderByOrderIndexAsc(quiz.getId())
                .size();
        return new QuizSummaryResponse(
                quiz.getId(),
                quiz.getSubject().getId(),
                quiz.getSubject().getTitle(),
                quiz.getLearningMaterial() == null ? null : quiz.getLearningMaterial().getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                activeQuestionCount,
                quiz.getPassingPercentage()
        );
    }

    private QuizAdminResponse toAdminResponse(Quiz quiz) {
        List<QuizQuestionResponse> questions = quiz.getQuestions().stream()
                .map(question -> toQuestionResponse(question, true, true))
                .toList();
        return new QuizAdminResponse(
                quiz.getId(),
                quiz.getSubject().getId(),
                quiz.getLearningMaterial() == null ? null : quiz.getLearningMaterial().getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getPassingPercentage(),
                quiz.isPublished(),
                quiz.getCreatedAt(),
                quiz.getUpdatedAt(),
                questions
        );
    }

    private QuizDetailResponse toStudentDetail(Quiz quiz) {
        List<QuizQuestionResponse> questions = questionRepository
                .findByQuiz_IdAndActiveTrueOrderByOrderIndexAsc(quiz.getId())
                .stream()
                .map(question -> toQuestionResponse(question, false, false))
                .toList();
        return new QuizDetailResponse(
                quiz.getId(),
                quiz.getSubject().getId(),
                quiz.getLearningMaterial() == null ? null : quiz.getLearningMaterial().getId(),
                quiz.getTitle(),
                quiz.getDescription(),
                quiz.getPassingPercentage(),
                questions
        );
    }

    private QuizQuestionResponse toQuestionResponse(
            QuizQuestion question,
            boolean includeInactive,
            boolean includeCorrectness) {
        List<QuizOption> options = includeInactive
                ? question.getOptions()
                : optionRepository.findByQuestion_IdAndActiveTrueOrderByIdAsc(question.getId());
        List<QuizOptionResponse> optionResponses = options.stream()
                .filter(option -> includeInactive || option.isActive())
                .map(option -> new QuizOptionResponse(
                        option.getId(),
                        option.getOptionText(),
                        includeCorrectness ? option.isCorrect() : null))
                .toList();
        return new QuizQuestionResponse(
                question.getId(),
                question.getQuestionText(),
                question.getOrderIndex(),
                question.getPoints(),
                includeCorrectness ? question.getExplanation() : null,
                optionResponses
        );
    }

    private QuizResultResponse toResult(QuizAttempt attempt) {
        return toResult(attempt, attempt.getAnswers());
    }

    private QuizResultResponse toResult(QuizAttempt attempt, List<QuizAttemptAnswer> answers) {
        List<QuizAnswerResultResponse> answerResponses = answers.stream()
                .map(answer -> new QuizAnswerResultResponse(
                        answer.getQuestion() == null ? null : answer.getQuestion().getId(),
                        answer.getQuestionTextSnapshot(),
                        answer.getSelectedOptionTextSnapshot(),
                        answer.getCorrectOptionTextSnapshot(),
                        answer.getExplanationSnapshot(),
                        answer.getPointsEarned(),
                        answer.isCorrect()))
                .toList();
        return new QuizResultResponse(
                attempt.getId(),
                attempt.getQuiz().getId(),
                attempt.getQuiz().getTitle(),
                attempt.getAttemptNumber(),
                attempt.getScore(),
                attempt.getTotalPoints(),
                attempt.getPercentage(),
                attempt.isPassed(),
                attempt.getSubmittedAt(),
                answerResponses
        );
    }

    private IllegalArgumentException badRequest(String message) {
        return new IllegalArgumentException(
                HttpStatus.BAD_REQUEST.value(),
                message,
                Collections.emptyMap()
        );
    }

    private ResourceNotFoundException notFound(String message) {
        return new ResourceNotFoundException(
                HttpStatus.NOT_FOUND.value(),
                message,
                Collections.emptyMap()
        );
    }
}
