package com.ctu.ictlearninghub.auth.service.authservice.authimpl;

import com.ctu.ictlearninghub.auth.dto.authdto.AuthResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.ForgotPasswordRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.LoginRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.MessageResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.ResetPasswordRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.StudentVerificationResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.UserResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.TeacherRegisterRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.TeacherVerificationResponse;
import com.ctu.ictlearninghub.auth.service.authservice.ProfilePictureStorageService;
import com.ctu.ictlearninghub.auth.entity.authentity.BlacklistedToken;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.authentity.VerificationToken;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.TokenType;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.repository.authrepo.BlacklistedTokenRepository;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.authrepo.VerificationTokenRepository;
import com.ctu.ictlearninghub.auth.security.JwtService;
import com.ctu.ictlearninghub.auth.service.authservice.AuthService;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.DuplicateAccountException;
import com.ctu.ictlearninghub.common.exception.IllegalArgumentException;
import com.ctu.ictlearninghub.common.exception.InvalidCredentialsException;
import com.ctu.ictlearninghub.common.exception.InvalidTokenException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Locale;
import java.util.List;
import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {
    private static final String GENERIC_RESET_MESSAGE =
            "If an account exists for that email, password reset instructions have been sent.";

    private final UserRepository userRepository;
    private final VerificationTokenRepository tokenRepository;
    private final BlacklistedTokenRepository blacklistedTokenRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final boolean mailEnabled;
    private final String mailFrom;
    private final String backendUrl;
    private final ProfilePictureStorageService profilePictureStorageService;

    public AuthServiceImpl(UserRepository userRepository,
                           VerificationTokenRepository tokenRepository,
                           BlacklistedTokenRepository blacklistedTokenRepository,
                           JwtService jwtService,
                           PasswordEncoder passwordEncoder,
                           ObjectProvider<JavaMailSender> mailSenderProvider,
                           @Value("${spring.mail.enabled:false}") boolean mailEnabled,
                           @Value("${spring.mail.username:}") String mailFrom,
                           @Value("${app.backend.url:http://localhost:8080}") String backendUrl,
                           ProfilePictureStorageService profilePictureStorageService) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.blacklistedTokenRepository = blacklistedTokenRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.mailSenderProvider = mailSenderProvider;
        this.mailEnabled = mailEnabled;
        this.mailFrom = mailFrom;
        this.backendUrl = backendUrl.replaceAll("/$", "");
        this.profilePictureStorageService = profilePictureStorageService;
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        validateRegistration(request);

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String studentId = request.getStudentId().trim();
        if (userRepository.existsByEmailIgnoreCase(email) || userRepository.existsByStudentId(studentId)) {
            throw new DuplicateAccountException(HttpStatus.CONFLICT.value(), "An account with those details already exists",
                    Collections.emptyMap());
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setStudentId(studentId);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setYearLevel(YearLevel.fromLevel(request.getYearLevel()));
        user.setRole(Role.STUDENT);
        user.setVerified(false);
        user = userRepository.save(user);

        String verificationToken = createToken(user, TokenType.ACCOUNT_VERIFICATION);
        sendEmail(user.getEmail(), "Verify your ICT Learning Hub account",
                "Verify your account using this link: " + backendUrl + "/api/auth/verify?token=" + verificationToken);

        String message = mailEnabled
                ? "Registration successful. Check your email to verify your account."
                : "Registration successful. Email delivery is disabled; enable mail to send verification instructions.";
        return new RegisterResponse(user, message);
    }

    @Override
    @Transactional
    public RegisterResponse registerTeacher(TeacherRegisterRequest request) {
        if (request == null || request.getFullName() == null || request.getFullName().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()
                || request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(HttpStatus.BAD_REQUEST.value(), "All required fields must be valid",
                    Collections.emptyMap());
        }

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateAccountException(HttpStatus.CONFLICT.value(), "An account with those details already exists",
                    Collections.emptyMap());
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.TEACHER);
        user.setYearLevel(null);
        user.setVerified(false);
        user = userRepository.save(user);

        return new RegisterResponse(user,
                "Registration submitted. An administrator will review and activate your teacher account.");
    }

    @Override
    @Transactional
    public MessageResponse verifyAccount(String token) {
        VerificationToken verificationToken = findUsableToken(token, TokenType.ACCOUNT_VERIFICATION);
        verificationToken.setUsed(true);
        User user = verificationToken.getUserId();
        user.setVerified(true);
        userRepository.save(user);
        tokenRepository.save(verificationToken);
        return message("Account verified. You can now sign in.");
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        return authenticate(request, false);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse loginTeacher(LoginRequest request) {
        return authenticate(request, true);
    }

    private AuthResponse authenticate(LoginRequest request, boolean teacherLogin) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        Optional<User> candidate = userRepository.findByEmailIgnoreCase(email);
        if (candidate.isEmpty() || !passwordEncoder.matches(request.getPassword(), candidate.get().getPassword())
                || (teacherLogin != (candidate.get().getRole() == Role.TEACHER))) {
            throw new InvalidCredentialsException(HttpStatus.UNAUTHORIZED.value(), "Invalid email or password",
                    Collections.emptyMap());
        }

        User user = candidate.get();
        if (!user.isVerified()) {
            throw new AccountNotVerifiedException(HttpStatus.FORBIDDEN.value(), "Account is not verified",
                    Collections.emptyMap());
        }
        return new AuthResponse(jwtService.generateToken(user), user, jwtService.getExpirationSeconds());
    }

    @Override
    @Transactional
    public MessageResponse logout(String bearerToken) {
        String tokenHash = JwtService.hashToken(bearerToken);
        if (!blacklistedTokenRepository.existsByToken(tokenHash)) {
            LocalDateTime expiresAt = jwtService.extractExpiration(bearerToken).atZone(ZoneOffset.UTC).toLocalDateTime();
            blacklistedTokenRepository.deleteAllByExpiresAtBefore(LocalDateTime.now(ZoneOffset.UTC));
            blacklistedTokenRepository.save(new BlacklistedToken(expiresAt, tokenHash));
        }
        return message("Signed out successfully.");
    }

    @Override
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            String resetToken = createToken(user, TokenType.PASSWORD_RESET);
            sendEmail(user.getEmail(), "Reset your ICT Learning Hub password",
                    "Use this password reset token in the app: " + resetToken);
        });
        return message(GENERIC_RESET_MESSAGE);
    }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        if (request == null || request.getNewPassword() == null
                || request.getNewPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException(HttpStatus.BAD_REQUEST.value(), "Password must not exceed 72 UTF-8 bytes",
                    Collections.emptyMap());
        }
        VerificationToken resetToken = findUsableToken(request.getResetToken(), TokenType.PASSWORD_RESET);
        User user = resetToken.getUserId();
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.incrementTokenVersion();
        resetToken.setUsed(true);
        userRepository.save(user);
        tokenRepository.save(resetToken);
        return message("Password reset successfully. Please sign in again.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentVerificationResponse> getPendingStudents() {
        return userRepository.findUnverifiedUsersByRole(Role.STUDENT).stream()
                .map(this::toStudentVerificationResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeacherVerificationResponse> getPendingTeachers() {
        return userRepository.findUnverifiedUsersByRole(Role.TEACHER).stream()
                .map(this::toTeacherVerificationResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentVerificationResponse> searchStudents(String query) {
        if (query == null || query.trim().isBlank()) {
            return List.of();
        }
        String pattern = "%" + query.trim().toLowerCase() + "%";
        return userRepository.searchVerifiedUsersByRole(Role.STUDENT, pattern).stream()
                .map(this::toStudentVerificationResponse)
                .toList();
    }

    @Override
    @Transactional
    public StudentVerificationResponse verifyStudentByAdmin(long studentId) {
        User student = userRepository.findById(studentId)
                .filter(user -> user.getRole() == Role.STUDENT)
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                        "Student not found", Collections.emptyMap()));
        student.setVerified(true);
        userRepository.save(student);
        tokenRepository.deleteAllByUserIdAndTokenType(student, TokenType.ACCOUNT_VERIFICATION);
        return toStudentVerificationResponse(student);
    }

    @Override
    @Transactional
    public TeacherVerificationResponse verifyTeacherByAdmin(long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .filter(user -> user.getRole() == Role.TEACHER)
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                        "Teacher not found", Collections.emptyMap()));
        teacher.setVerified(true);
        userRepository.save(teacher);
        tokenRepository.deleteAllByUserIdAndTokenType(teacher, TokenType.ACCOUNT_VERIFICATION);
        return toTeacherVerificationResponse(teacher);
    }

    @Override
    @Transactional
    public void removePendingStudent(long studentId) {
        User student = userRepository.findById(studentId)
                .filter(user -> user.getRole() == Role.STUDENT && !user.isVerified())
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                        "Pending student not found", Collections.emptyMap()));
        tokenRepository.deleteAllByUserId(student);
        userRepository.delete(student);
    }

    @Override
    @Transactional
    public void removePendingTeacher(long teacherId) {
        User teacher = userRepository.findById(teacherId)
                .filter(user -> user.getRole() == Role.TEACHER && !user.isVerified())
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                        "Pending teacher not found", Collections.emptyMap()));
        tokenRepository.deleteAllByUserId(teacher);
        userRepository.delete(teacher);
    }

    @Override
    @Transactional
    public UserResponse updateProfilePicture(long userId, MultipartFile file) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                        "User not found", Collections.emptyMap()));
        String oldProfilePictureUrl = user.getProfilePictureUrl();
        String profilePictureUrl = profilePictureStorageService.store(file, userId);
        user.setProfilePictureUrl(profilePictureUrl);
        UserResponse response = UserResponse.from(userRepository.save(user));
        profilePictureStorageService.deletePreviousPicture(oldProfilePictureUrl, profilePictureUrl, userId);
        return response;
    }

    @Override
    @Transactional
    public UserResponse updateProfilePicture(long userId, String profilePictureUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(HttpStatus.NOT_FOUND.value(),
                        "User not found", Collections.emptyMap()));
        String oldProfilePictureUrl = user.getProfilePictureUrl();
        user.setProfilePictureUrl(profilePictureUrl);
        UserResponse response = UserResponse.from(userRepository.save(user));
        profilePictureStorageService.deletePreviousPicture(oldProfilePictureUrl, profilePictureUrl, userId);
        return response;
    }

    private StudentVerificationResponse toStudentVerificationResponse(User user) {
        return new StudentVerificationResponse(user.getId(), user.getFullName(), user.getStudentId(),
                user.getEmail(), user.getYearLevel(), user.isVerified());
    }

    private TeacherVerificationResponse toTeacherVerificationResponse(User user) {
        return new TeacherVerificationResponse(user.getId(), user.getFullName(), user.getEmail(), user.isVerified());
    }

    private void validateRegistration(RegisterRequest request) {
        if (request == null || request.getFullName() == null || request.getFullName().isBlank()
                || request.getStudentId() == null || request.getStudentId().isBlank()
                || request.getEmail() == null || request.getEmail().isBlank()
                || request.getPassword() == null || request.getPassword().isBlank()
                || request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72
                || request.getYearLevel() == null || request.getYearLevel() < 1 || request.getYearLevel() > 3) {
            throw new IllegalArgumentException(HttpStatus.BAD_REQUEST.value(), "All required fields must be valid",
                    Collections.emptyMap());
        }
    }

    private String createToken(User user, TokenType tokenType) {
        tokenRepository.deleteAllByUserIdAndTokenType(user, tokenType);
        VerificationToken token = new VerificationToken(user, tokenType);
        tokenRepository.save(token);
        return token.getToken();
    }

    private VerificationToken findUsableToken(String rawToken, TokenType tokenType) {
        if (rawToken == null || rawToken.isBlank()) {
            throw invalidToken();
        }
        VerificationToken token = tokenRepository.findByTokenAndTokenType(rawToken, tokenType)
                .orElseThrow(this::invalidToken);
        if (token.isUsed() || token.isExpired()) {
            throw invalidToken();
        }
        return token;
    }

    private InvalidTokenException invalidToken() {
        return new InvalidTokenException(HttpStatus.BAD_REQUEST.value(), "Verification or reset token is invalid or expired",
                Collections.emptyMap());
    }

    private void sendEmail(String recipient, String subject, String body) {
        if (!mailEnabled) {
            return;
        }
        if (mailFrom.isBlank()) {
            throw new IllegalStateException("Configure MAIL_USERNAME before enabling email delivery");
        }
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null) {
            throw new IllegalStateException("Configure an SMTP host before enabling email delivery");
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(recipient);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    private MessageResponse message(String text) {
        return new MessageResponse(text, LocalDateTime.now());
    }
}
