package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.authentity.VerificationToken;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.TokenType;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.authrepo.VerificationTokenRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AdminStudentVerificationIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationTokenRepository tokenRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void adminCanReviewAndVerifyStudentButStudentCannot() throws Exception {
        User admin = new User();
        admin.setFullName("Test Admin");
        admin.setEmail("verification-admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin-password"));
        admin.setRole(Role.ADMIN);
        admin.setYearLevel(YearLevel.FIRST_YEAR);
        admin.setVerified(true);
        userRepository.save(admin);

        MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"verification-admin@example.com","password":"admin-password"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = JsonPath.read(adminLogin.getResponse().getContentAsString(), "$.accessToken");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Pending Student","studentId":"VERIFY-001",
                                "email":"pending-student@example.com","password":"student-password","yearLevel":1}
                                """))
                .andExpect(status().isCreated());
        User student = userRepository.findByEmailIgnoreCase("pending-student@example.com").orElseThrow();

        mockMvc.perform(get("/api/admin/students/pending").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.userId == " + student.getId() + ")]", org.hamcrest.Matchers.hasSize(1)));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"pending-student@example.com","password":"student-password"}
                                """))
                .andExpect(status().isForbidden())
                .andReturn();
        mockMvc.perform(patch("/api/admin/students/{studentId}/verify", student.getId()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/admin/students/{studentId}/verify", student.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(student.getId()))
                .andExpect(jsonPath("$.verified").value(true));

        mockMvc.perform(get("/api/admin/students/pending").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.userId == " + student.getId() + ")]", org.hamcrest.Matchers.hasSize(0)));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"pending-student@example.com","password":"student-password"}
                                """))
                .andExpect(status().isOk())
                .andDo(result -> {
                    String studentToken = JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");
                    mockMvc.perform(get("/api/admin/students/pending")
                                    .header("Authorization", "Bearer " + studentToken))
                            .andExpect(status().isForbidden());
                });
    }

    @Test
    void adminCanPermanentlyRemovePendingStudentAndVerificationToken() throws Exception {
        User admin = new User();
        admin.setFullName("Removal Admin");
        admin.setEmail("removal-admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin-password"));
        admin.setRole(Role.ADMIN);
        admin.setYearLevel(YearLevel.FIRST_YEAR);
        admin.setVerified(true);
        userRepository.save(admin);

        User student = new User();
        student.setFullName("Pending Student");
        student.setStudentId("REMOVE-001");
        student.setEmail("remove-student@example.com");
        student.setPassword(passwordEncoder.encode("student-password"));
        student.setRole(Role.STUDENT);
        student.setYearLevel(YearLevel.FIRST_YEAR);
        student.setVerified(false);
        student = userRepository.save(student);
        VerificationToken verificationToken =
                tokenRepository.save(new VerificationToken(student, TokenType.ACCOUNT_VERIFICATION));

        MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"removal-admin@example.com","password":"admin-password"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = JsonPath.read(adminLogin.getResponse().getContentAsString(), "$.accessToken");

        mockMvc.perform(delete("/api/admin/students/{studentId}", student.getId()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/admin/students/{studentId}", student.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.existsById(student.getId()));
        assertFalse(tokenRepository.existsById(verificationToken.getId()));
    }
}
