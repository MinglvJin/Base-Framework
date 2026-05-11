package com.ander.baseframework.logging.filter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AccessLogFilterTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getRequest_shouldReturnSuccess() throws Exception {
        mockMvc.perform(get("/test/access"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
    }

    @Test
    void getWithQueryParam_shouldReturnSuccess() throws Exception {
        mockMvc.perform(get("/test/access-with-query?param=value"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));
    }

    @Test
    void postWithBody_shouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/test/access-body")
                        .contentType("application/json")
                        .content("{\"key\":\"value\"}"))
                .andExpect(status().isOk())
                .andExpect(content().string("echo: {\"key\":\"value\"}"));
    }

}
