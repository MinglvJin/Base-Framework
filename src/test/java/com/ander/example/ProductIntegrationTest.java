package com.ander.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static String adminToken;
    private static Long productId;

    // ---- Setup: login ----

    @Test
    @Order(1)
    void login_admin() throws Exception {
        String resp = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getResponse().getContentAsString();

        adminToken = objectMapper.readTree(resp).get("data").get("token").asText();
    }

    // ---- Create ----

    @Test
    @Order(2)
    void createProduct_shouldReturnResultWithData() throws Exception {
        String resp = mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Test Product","description":"A test","price":99.99,"stock":100}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("Test Product"))
                .andExpect(jsonPath("$.data.price").value(99.99))
                .andExpect(jsonPath("$.data.stock").value(100))
                .andExpect(jsonPath("$.data.active").value(true))
                .andExpect(jsonPath("$.data.createTime").isNotEmpty())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andReturn().getResponse().getContentAsString();

        productId = objectMapper.readTree(resp).get("data").get("id").asLong();
    }

    // ---- Validation ----

    @Test
    @Order(3)
    void createProduct_validationError_shouldReturn4000() throws Exception {
        mockMvc.perform(post("/api/products")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","price":-1,"stock":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(4000))
                .andExpect(jsonPath("$.detail").value(containsString("商品名称不能为空")))
                .andExpect(jsonPath("$.detail").value(containsString("价格必须大于0")))
                .andExpect(jsonPath("$.detail").value(containsString("库存不能为空")));
    }

    // ---- Read (list) ----

    @Test
    @Order(4)
    void listProducts_shouldReturnPage() throws Exception {
        mockMvc.perform(get("/api/products?page=1&size=10")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records[0].name").value("Test Product"))
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    @Order(5)
    void listProducts_withKeyword_shouldFilter() throws Exception {
        mockMvc.perform(get("/api/products?keyword=NonExistent")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0));
    }

    // ---- Read (by ID) ----

    @Test
    @Order(6)
    void getById_shouldReturnProduct() throws Exception {
        mockMvc.perform(get("/api/products/" + productId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Test Product"));
    }

    @Test
    @Order(7)
    void getById_notFound_shouldReturn404Error() throws Exception {
        mockMvc.perform(get("/api/products/99999")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(4004))
                .andExpect(jsonPath("$.detail").value(containsString("Product not found")));
    }

    // ---- Update ----

    @Test
    @Order(8)
    void updateProduct_shouldReturnUpdated() throws Exception {
        mockMvc.perform(put("/api/products/" + productId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Updated Product","price":49.99,"stock":50,"description":"updated"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Updated Product"))
                .andExpect(jsonPath("$.data.price").value(49.99))
                .andExpect(jsonPath("$.data.stock").value(50));
    }

    // ---- Toggle active ----

    @Test
    @Order(9)
    void toggleActive_shouldFlipStatus() throws Exception {
        mockMvc.perform(put("/api/products/" + productId + "/toggle-active")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // Verify it's now inactive
        mockMvc.perform(get("/api/products/" + productId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(jsonPath("$.data.active").value(false));
    }

    // ---- Delete ----

    @Test
    @Order(10)
    void deleteProduct_shouldReturn200() throws Exception {
        mockMvc.perform(delete("/api/products/" + productId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        // Verify deleted
        mockMvc.perform(get("/api/products/" + productId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(jsonPath("$.code").value(4004));
    }

    // ---- Unauthenticated ----

    @Test
    @Order(11)
    void unauthenticated_should403() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isForbidden());
    }
}
