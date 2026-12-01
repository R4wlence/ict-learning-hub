package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.dto.m4dto.QuizDetailResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizOptionRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizQuestionRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizResultResponse;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSubmitAnswerRequest;
import com.ctu.ictlearninghub.auth.dto.m4dto.QuizSubmitRequest;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.service.m4service.QuizService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class QuizServiceIntegrationTest {
    @Autowired
    private QuizService quizService;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void createsQuizHidesAnswersUntilSubmissionAndSavesAttemptReview() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
        Subject subject = new Subject();
        subject.setCode("Q" + suffix);
        subject.setTitle("Quiz test");
        subject.setYearLevel(YearLevel.FIRST_YEAR);
        subject = subjectRepository.save(subject);

        User user = new User();
        user.setFullName("Quiz Test Student");
        user.setEmail("quiz-" + suffix + "@example.com");
        user.setPassword("not-used");
        user.setRole(Role.STUDENT);
        user.setYearLevel(YearLevel.FIRST_YEAR);
        user.setVerified(true);
        user = userRepository.save(user);

        QuizOptionRequest incorrectOption = new QuizOptionRequest();
        incorrectOption.setOptionText("Incorrect");
        incorrectOption.setCorrect(false);
        QuizOptionRequest correctOption = new QuizOptionRequest();
        correctOption.setOptionText("Correct");
        correctOption.setCorrect(true);

        QuizQuestionRequest question = new QuizQuestionRequest();
        question.setQuestionText("Which option is correct?");
        question.setExplanation("The second option is correct.");
        question.setPoints(3);
        question.setOptions(List.of(incorrectOption, correctOption));

        QuizRequest quizRequest = new QuizRequest();
        quizRequest.setSubjectId(subject.getId());
        quizRequest.setTitle("Quiz test");
        quizRequest.setPassingPercentage(70);
        quizRequest.setPublished(true);
        quizRequest.setQuestions(List.of(question));

        long quizId = quizService.createQuiz(quizRequest).getId();
        QuizDetailResponse detail = quizService.getQuizForStudent(quizId, user.getEmail());
        assertEquals(1, detail.getQuestions().size());
        assertEquals(2, detail.getQuestions().get(0).getOptions().size());
        assertTrue(detail.getQuestions().get(0).getOptions().stream()
                .allMatch(option -> option.getCorrect() == null));

        QuizSubmitAnswerRequest answer = new QuizSubmitAnswerRequest();
        answer.setQuestionId(detail.getQuestions().get(0).getId());
        answer.setSelectedOptionId(detail.getQuestions().get(0).getOptions().get(1).getId());
        QuizSubmitRequest submitRequest = new QuizSubmitRequest();
        submitRequest.setAnswers(List.of(answer));

        QuizResultResponse result =
                quizService.submitQuizAttempt(quizId, submitRequest, user.getEmail());
        assertEquals(3, result.getScore());
        assertEquals(3, result.getTotalPoints());
        assertEquals(100.0, result.getPercentage());
        assertTrue(result.isPassed());
        assertEquals("Correct", result.getAnswers().get(0).getCorrectOptionText());

        QuizResultResponse review =
                quizService.getAttemptReview(result.getAttemptId(), user.getEmail());
        assertEquals(result.getAttemptId(), review.getAttemptId());
        assertTrue(review.getAnswers().get(0).isCorrect());
        assertEquals("The second option is correct.", review.getAnswers().get(0).getExplanation());
        assertEquals("Correct", review.getAnswers().get(0).getSelectedOptionText());
    }
}
