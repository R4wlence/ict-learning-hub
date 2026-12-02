package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.dto.authdto.AuthResponse;
import com.ctu.ictlearninghub.auth.dto.authdto.LoginRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterRequest;
import com.ctu.ictlearninghub.auth.dto.authdto.RegisterResponse;
import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.authentity.VerificationToken;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.repository.authrepo.BlacklistedTokenRepository;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.authrepo.VerificationTokenRepository;
import com.ctu.ictlearninghub.auth.security.JwtService;
import com.ctu.ictlearninghub.auth.service.authservice.ProfilePictureStorageService;
import com.ctu.ictlearninghub.auth.service.authservice.authimpl.AuthServiceImpl;
import com.ctu.ictlearninghub.common.exception.AccountNotVerifiedException;
import com.ctu.ictlearninghub.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceImplTest {
    private UserRepository userRepository;
    private VerificationTokenRepository tokenRepository;
    private JwtService jwtService;
    private PasswordEncoder passwordEncoder;
    private ProfilePictureStorageService profilePictureStorageService;
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        tokenRepository = mock(VerificationTokenRepository.class);
        BlacklistedTokenRepository blacklistRepository = mock(BlacklistedTokenRepository.class);
        jwtService = mock(JwtService.class);
        passwordEncoder = mock(PasswordEncoder.class);
        @SuppressWarnings("unchecked")
        ObjectProvider<JavaMailSender> mailSenderProvider = mock(ObjectProvider.class);
        profilePictureStorageService = mock(ProfilePictureStorageService.class);
        authService =  new AuthServiceImpl(userRepository, tokenRepository, blacklistRepository,
                jwtService, passwordEncoder, mailSenderProvider, false, "", "http://localhost:8080",
                profilePictureStorageService);
    }

    @Test
    void registrationHashesPasswordAndAlwaysAssignsStudentRole() {
        when(userRepository.existsByEmailIgnoreCase(any())).thenReturn(false);
        when(userRepository.existsByStudentId(any())).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(tokenRepository.save(any(VerificationToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterResponse response = authService.register(
                new RegisterRequest(" STUDENT@EXAMPLE.COM ", " Student Name ", "password123", " S001 ", 2));

        assertEquals("student@example.com", response.getEmail());
        assertFalse(response.isVerified());
        org.mockito.ArgumentCaptor<User> userCaptor = org.mockito.ArgumentCaptor.forClass(User.class);
        org.mockito.Mockito.verify(userRepository).save(userCaptor.capture());
        User createdUser = userCaptor.getValue();
        assertEquals("encoded-password", createdUser.getPassword());
        assertEquals(Role.STUDENT, createdUser.getRole());
        assertEquals(YearLevel.SECOND_YEAR, createdUser.getYearLevel());
    }

    @Test
    void unverifiedAccountCannotLogIn() {
        User user = new User();
        user.setEmail("student@example.com");
        user.setPassword("encoded-password");
        when(userRepository.findByEmailIgnoreCase("student@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);

        assertThrows(AccountNotVerifiedException.class,
                () -> authService.login(new LoginRequest("student@example.com", "password123")));
    }

    @Test
    void verifiedAccountReceivesJwtAndExpiry() {
        User user = new User();
        user.setEmail("student@example.com");
        user.setPassword("encoded-password");
        user.setRole(Role.STUDENT);
        user.setVerified(true);
        when(userRepository.findByEmailIgnoreCase("student@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "encoded-password")).thenReturn(true);
        when(jwtService.generateToken(user)).thenReturn("signed-token");
        when(jwtService.getExpirationSeconds()).thenReturn(3600L);

        AuthResponse response = authService.login(new LoginRequest("student@example.com", "password123"));

        assertEquals("signed-token", response.getAccessToken());
        assertEquals(3600L, response.getExpiresIn());
        assertTrue(response.getRole() == Role.STUDENT);
    }

    @Test
    void removingPendingStudentDeletesVerificationTokensAndAccount() {
        User student = new User();
        student.setRole(Role.STUDENT);
        when(userRepository.findById(42L)).thenReturn(Optional.of(student));

        authService.removePendingStudent(42L);

        verify(tokenRepository).deleteAllByUserId(student);
        verify(userRepository).delete(student);
    }

    @Test
    void removingVerifiedOrNonStudentAccountIsRejected() {
        User verifiedStudent = new User();
        verifiedStudent.setRole(Role.STUDENT);
        verifiedStudent.setVerified(true);
        when(userRepository.findById(42L)).thenReturn(Optional.of(verifiedStudent));

        assertThrows(ResourceNotFoundException.class, () -> authService.removePendingStudent(42L));

        User admin = new User();
        admin.setRole(Role.ADMIN);
        when(userRepository.findById(43L)).thenReturn(Optional.of(admin));

        assertThrows(ResourceNotFoundException.class, () -> authService.removePendingStudent(43L));
        verify(tokenRepository, never()).deleteAllByUserId(any(User.class));
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void updatesProfilePictureUrlAndRemovesPreviousStoredPicture() {
        User user = new User();
        user.setRole(Role.STUDENT);
        user.setProfilePictureUrl("http://localhost:8080/uploads/profile-pictures/42-old.jpg");
        when(userRepository.findById(42L)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);
        String profilePictureUrl = "https://res.cloudinary.com/example/image/upload/avatar.png";

        var response = authService.updateProfilePicture(42L, profilePictureUrl);

        assertEquals(profilePictureUrl, response.profilePictureUrl());
        verify(profilePictureStorageService).deletePreviousPicture(
                "http://localhost:8080/uploads/profile-pictures/42-old.jpg", profilePictureUrl, 42L);
    }
}
