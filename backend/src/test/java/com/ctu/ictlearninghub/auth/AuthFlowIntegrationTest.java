package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.entity.authentity.VerificationToken;
import com.ctu.ictlearninghub.auth.entity.enums.TokenType;
import com.ctu.ictlearninghub.auth.repository.authrepo.VerificationTokenRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VerificationTokenRepository tokenRepository;

    @Test
    void registrationVerificationLoginAuthorizationAndLogoutWorkEndToEnd() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/verify")).andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Test Student","studentId":"S-1001","email":"student@example.com",
                                "password":"strong-password","yearLevel":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").doesNotExist())
                .andExpect(jsonPath("$.verified").value(false));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"student@example.com","password":"strong-password"}
                                """))
                .andExpect(status().isForbidden());

        VerificationToken verificationToken = tokenRepository.findAll().stream()
                .filter(token -> token.getTokenType() == TokenType.ACCOUNT_VERIFICATION)
                .findFirst().orElseThrow();
        assertNotNull(verificationToken.getToken());

        mockMvc.perform(get("/api/auth/verify").param("token", verificationToken.getToken()))
                .andExpect(status().isOk());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"student@example.com","password":"strong-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andReturn();
        String accessToken = JsonPath.read(loginResult.getResponse().getContentAsString(), "$.accessToken");

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("student@example.com"));
        mockMvc.perform(get("/api/admin/secret").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"student@example.com\"}"))
                .andExpect(status().isOk());
        VerificationToken resetToken = tokenRepository.findAll().stream()
                .filter(token -> token.getTokenType() == TokenType.PASSWORD_RESET)
                .findFirst().orElseThrow();
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"resetToken":"%s","newPassword":"new-strong-password"}
                                """.formatted(resetToken.getToken())))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isUnauthorized());

        MvcResult renewedLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"student@example.com","password":"new-strong-password"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String renewedAccessToken = JsonPath.read(renewedLogin.getResponse().getContentAsString(), "$.accessToken");
        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + renewedAccessToken))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + renewedAccessToken))
                .andExpect(status().isUnauthorized());
    }
}
