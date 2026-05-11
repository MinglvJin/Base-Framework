package com.ander.baseframework.web.handler;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void businessException_shouldReturnResultWithErrorCode() throws Exception {
        mockMvc.perform(get("/test/exception/business"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(4001))
                .andExpect(jsonPath("$.message").value("Unauthorized"))
                .andExpect(jsonPath("$.detail").value("test detail"))
                .andExpect(jsonPath("$.timestamp").isNumber())
                .andExpect(jsonPath("$.data").doesNotExist());
    }

    @Test
    void businessException_noDetail_shouldHaveNullDetail() throws Exception {
        mockMvc.perform(get("/test/exception/business-no-detail"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(4003))
                .andExpect(jsonPath("$.detail").doesNotExist());
    }

    @Test
    void validationFailure_shouldReturn4000() throws Exception {
        String body = """
                {"name":"","age":null}
                """;

        mockMvc.perform(post("/test/exception/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4000))
                .andExpect(jsonPath("$.detail").value(containsString("name is required")))
                .andExpect(jsonPath("$.detail").value(containsString("age is required")));
    }

    @Test
    void missingRequestParam_shouldReturn4000() throws Exception {
        mockMvc.perform(get("/test/exception/missing-param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4000))
                .andExpect(jsonPath("$.detail").value(containsString("required")));
    }

    @Test
    void typeMismatch_shouldReturn4000() throws Exception {
        mockMvc.perform(get("/test/exception/type-mismatch?num=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4000));
    }

    @Test
    void unknownException_shouldReturn5000() throws Exception {
        mockMvc.perform(get("/test/exception/unknown"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(5000))
                .andExpect(jsonPath("$.message").value("Internal error"))
                .andExpect(jsonPath("$.detail").value("Something went wrong"));
    }

    @Test
    void invalidJson_shouldReturn4000() throws Exception {
        mockMvc.perform(post("/test/exception/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4000));
    }

    @Test
    void validationSingleField_shouldReturnDetail() throws Exception {
        String body = """
                {"name":"ok","age":null}
                """;

        mockMvc.perform(post("/test/exception/validation")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4000))
                .andExpect(jsonPath("$.detail").value(containsString("age is required")));
    }
}
