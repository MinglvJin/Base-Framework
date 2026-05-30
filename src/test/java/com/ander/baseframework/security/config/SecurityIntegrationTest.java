package com.ander.baseframework.security.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static String adminToken;

    // ============ Login Tests ============

    @Test
    @Order(1)
    void login_validCredentials_shouldReturnToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.userId").value(1))
                .andReturn();

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        adminToken = root.get("data").get("token").asText();
    }

    @Test
    @Order(2)
    void login_wrongPassword_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"wrongpassword\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(4001))
                .andExpect(jsonPath("$.detail").value(containsString("Invalid username or password")));
    }

    @Test
    @Order(3)
    void login_nonExistentUser_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"ghost\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(4001));
    }

    @Test
    @Order(4)
    void login_emptyUsername_shouldReturn401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(4001));
    }

    @Test
    @Order(5)
    void loginResponse_jwtShouldHaveThreeParts() throws Exception {
        String[] parts = adminToken.split("\\.");
        org.assertj.core.api.Assertions.assertThat(parts).hasSize(3);
    }

    // ============ Unauthenticated Access ============

    @Test
    @Order(6)
    void noToken_protectedEndpoint_should403() throws Exception {
        mockMvc.perform(get("/api/test/protected"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(7)
    void noToken_adminEndpoint_should403() throws Exception {
        mockMvc.perform(delete("/api/test/admin"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(8)
    void loginEndpoint_shouldBeAccessibleWithoutToken() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk());
    }

    // ============ Authenticated Access ============

    @Test
    @Order(9)
    void validToken_protectedEndpoint_should200() throws Exception {
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(10)
    void validToken_adminEndpoint_should200() throws Exception {
        mockMvc.perform(delete("/api/test/admin")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @Order(11)
    void h2Console_shouldNotBeBlockedBySecurity() throws Exception {
        mockMvc.perform(get("/h2-console/"))
                .andExpect(result -> {
                    int status = result.getResponse().getStatus();
                    if (status == 403) {
                        throw new AssertionError("H2 console should not be blocked by security (got 403)");
                    }
                });
    }

    // ============ Invalid Token Tests ============

    @Test
    @Order(12)
    void malformedToken_should403() throws Exception {
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer not.a.real.jwt"))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(13)
    void missingBearerPrefix_should403() throws Exception {
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", adminToken))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(14)
    void emptyAuthHeader_should403() throws Exception {
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", ""))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(15)
    void tamperedToken_should403() throws Exception {
        String tampered = adminToken.substring(0, adminToken.length() - 2) + "XX";
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer " + tampered))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(16)
    void emptyTokenBody_should403() throws Exception {
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer "))
                .andExpect(status().isForbidden());
    }

    // ============ Login Response Validation ============

    @Test
    @Order(17)
    void login_jwtFormat_shouldBeValid() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").value(matchesPattern(
                        "^[A-Za-z0-9\\-_]+\\.[A-Za-z0-9\\-_]+\\.[A-Za-z0-9\\-_]+$")));
    }

    @Test
    @Order(18)
    void login_timestamp_shouldBePresent() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.timestamp").isNumber());
    }

    // ============ Concurrent Login ============

    @Test
    @Order(19)
    void multipleLogins_shouldAllSucceed() throws Exception {
        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.token").isNotEmpty());
        }
    }

    // ============ Security Context Leak Test ============

    @Test
    @Order(20)
    void authenticatedRequest_shouldNotLeakContextToNextRequest() throws Exception {
        // First request with valid token
        mockMvc.perform(get("/api/test/protected")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        // Second request without token should still be forbidden
        mockMvc.perform(get("/api/test/protected"))
                .andExpect(status().isForbidden());
    }
}
