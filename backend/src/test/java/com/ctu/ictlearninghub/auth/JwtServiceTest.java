package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.security.JwtService;
import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {
    private final JwtService jwtService = new JwtService(
            Base64.getEncoder().encodeToString(new byte[32]), 3600);

    @Test
    void generatedTokenIsSignedAndBoundToUserAndTokenVersion() {
        User user = user();
        String token = jwtService.generateToken(user);

        assertEquals(user.getEmail(), jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, user));
        user.incrementTokenVersion();
        assertFalse(jwtService.isTokenValid(token, user));
    }

    @Test
    void modifiedSignatureIsRejected() {
        String token = jwtService.generateToken(user());
        String[] segments = token.split("\\.");
        char firstSignatureCharacter = segments[2].charAt(0);
        segments[2] = (firstSignatureCharacter == 'a' ? "b" : "a") + segments[2].substring(1);

        assertFalse(jwtService.isTokenValid(String.join(".", segments), user()));
    }

    private User user() {
        User user = new User();
        user.setEmail("student@example.com");
        user.setRole(Role.STUDENT);
        return user;
    }
}
