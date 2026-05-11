package com.ander.baseframework.logging.filter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TraceIdFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldSetTraceIdHeader() throws Exception {
        mockMvc.perform(get("/test/trace"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Trace-Id"));
    }

    @Test
    void shouldReuseIncomingTraceId() throws Exception {
        mockMvc.perform(get("/test/trace")
                        .header("X-Trace-Id", "my-custom-trace-id"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Trace-Id", "my-custom-trace-id"));
    }

    @Test
    void generatedTraceId_shouldBe32CharsHex() throws Exception {
        String header = mockMvc.perform(get("/test/trace"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getHeader("X-Trace-Id");

        assertThat(header).isNotNull().hasSize(32).matches("[0-9a-f]{32}");
    }

    @Test
    void blankIncomingTraceId_shouldGenerateNew() throws Exception {
        String header = mockMvc.perform(get("/test/trace")
                        .header("X-Trace-Id", "   "))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getHeader("X-Trace-Id");

        assertThat(header).isNotNull().hasSize(32);
    }
}
