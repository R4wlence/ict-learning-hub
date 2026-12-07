package com.ctu.ictlearninghub.auth;

import com.ctu.ictlearninghub.auth.entity.authentity.User;
import com.ctu.ictlearninghub.auth.entity.authentity.VerificationToken;
import com.ctu.ictlearninghub.auth.entity.enums.Role;
import com.ctu.ictlearninghub.auth.entity.enums.YearLevel;
import com.ctu.ictlearninghub.auth.entity.m2entity.Subject;
import com.ctu.ictlearninghub.auth.entity.m2entity.LearningMaterial;
import com.ctu.ictlearninghub.auth.entity.m3entity.StudentProgress;
import com.ctu.ictlearninghub.auth.repository.authrepo.UserRepository;
import com.ctu.ictlearninghub.auth.repository.authrepo.VerificationTokenRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.LearningMaterialRepository;
import com.ctu.ictlearninghub.auth.repository.m2repo.SubjectRepository;
import com.ctu.ictlearninghub.auth.repository.m3repo.StudentProgressRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TeacherFeaturesIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VerificationTokenRepository tokenRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private LearningMaterialRepository materialRepository;

    @Autowired
    private StudentProgressRepository progressRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void teacherCanManageClassesTrackStudentsAndSubmitMaterialsForAdminApproval() throws Exception {
        User student = new User();
        student.setFullName("Class Student");
        student.setStudentId("CLASS-001");
        student.setEmail("class-student@example.com");
        student.setPassword(passwordEncoder.encode("student-password"));
        student.setRole(Role.STUDENT);
        student.setYearLevel(YearLevel.FIRST_YEAR);
        student.setVerified(true);
        student = userRepository.save(student);

        Subject subject = new Subject();
        subject.setCode("TEACHER-101");
        subject.setTitle("Teacher Materials");
        subject.setYearLevel(YearLevel.FIRST_YEAR);
        subject = subjectRepository.save(subject);

        User admin = new User();
        admin.setFullName("Teacher Test Admin");
        admin.setEmail("teacher-admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin-password"));
        admin.setRole(Role.ADMIN);
        admin.setYearLevel(YearLevel.FIRST_YEAR);
        admin.setVerified(true);
        userRepository.save(admin);

        mockMvc.perform(post("/api/auth/teacher/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Test Teacher","email":"teacher@example.com",
                                "password":"teacher-password"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.verified").value(false))
                .andExpect(jsonPath("$.message").value(
                        "Registration submitted. An administrator will review and activate your teacher account."));

        User teacher = userRepository.findByEmailIgnoreCase("teacher@example.com").orElseThrow();
        assertFalse(tokenRepository.findAll().stream()
                .anyMatch(token -> token.getUserId().getId().equals(teacher.getId())));

        mockMvc.perform(post("/api/auth/teacher/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"teacher@example.com","password":"teacher-password"}
                                """))
                .andExpect(status().isForbidden());

        MvcResult adminLogin = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"teacher-admin@example.com","password":"admin-password"}
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = JsonPath.read(adminLogin.getResponse().getContentAsString(), "$.accessToken");
        mockMvc.perform(get("/api/admin/teachers/pending").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.userId == " + teacher.getId() + ")]",
                        org.hamcrest.Matchers.hasSize(1)));
        mockMvc.perform(patch("/api/admin/teachers/{teacherId}/verify", teacher.getId())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(teacher.getId()))
                .andExpect(jsonPath("$.verified").value(true));
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"teacher@example.com","password":"teacher-password"}
                                """))
                .andExpect(status().isUnauthorized());
        MvcResult teacherLogin = mockMvc.perform(post("/api/auth/teacher/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"teacher@example.com","password":"teacher-password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("TEACHER"))
                .andReturn();
        String teacherToken = JsonPath.read(teacherLogin.getResponse().getContentAsString(), "$.accessToken");
        mockMvc.perform(get("/api/admin/teachers/pending").header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isForbidden());

        MvcResult classResult = mockMvc.perform(post("/api/teacher/classes")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"ICT 1A\",\"description\":\"First-year class\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.students").isEmpty())
                .andReturn();
        Number classIdValue = JsonPath.read(classResult.getResponse().getContentAsString(), "$.id");
        long classId = classIdValue.longValue();

        mockMvc.perform(post("/api/teacher/classes/{classId}/students", classId)
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentId\":\"CLASS-001\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students[0].studentId").value("CLASS-001"));

        mockMvc.perform(get("/api/subject").header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(subject.getId()));

        MvcResult submittedMaterial = mockMvc.perform(post("/api/teacher/materials")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"subjectId":%d,"title":"Pending lesson","fileUrl":"https://example.com/lesson",
                                "allowDownload":false,"orderIndex":0}
                                """.formatted(subject.getId())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.approved").value(false))
                .andReturn();
        Number materialIdValue = JsonPath.read(submittedMaterial.getResponse().getContentAsString(), "$.id");
        long materialId = materialIdValue.longValue();
        mockMvc.perform(get("/api/material/subject/{subjectId}", subject.getId())
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        mockMvc.perform(get("/api/admin/materials/pending").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].submittedByName").value("Test Teacher"));
        mockMvc.perform(patch("/api/admin/materials/{materialId}/approve", materialId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.approved").value(true));

        LearningMaterial approvedMaterial = materialRepository.findById(materialId).orElseThrow();
        StudentProgress progress = new StudentProgress();
        progress.setUser(student);
        progress.setMaterial(approvedMaterial);
        progress.setLastPosition(120);
        progressRepository.save(progress);

        mockMvc.perform(get("/api/teacher/classes/{classId}/students/{studentId}/progress", classId, "CLASS-001")
                        .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value("CLASS-001"))
                .andExpect(jsonPath("$.progress[0].materialId").value(materialId))
                .andExpect(jsonPath("$.progress[0].lastPosition").value(120));
    }
}
