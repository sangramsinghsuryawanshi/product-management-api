package com.zest.assignment.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zest.assignment.dto.auth.LoginRequest;
import com.zest.assignment.dto.auth.RegisterRequest;
import com.zest.assignment.dto.item.ItemCreateRequest;
import com.zest.assignment.dto.product.ProductCreateRequest;
import com.zest.assignment.dto.product.ProductUpdateRequest;
import com.zest.assignment.entity.Role;
import com.zest.assignment.repository.ItemRepository;
import com.zest.assignment.repository.ProductRepository;
import com.zest.assignment.repository.RefreshTokenRepository;
import com.zest.assignment.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    private String adminToken;
    private String userToken;

    @BeforeEach
    void setUp() throws Exception {
        itemRepository.deleteAll();
        productRepository.deleteAll();
        refreshTokenRepository.deleteAll();
        userRepository.deleteAll();

        // 1. Register and login ADMIN
        RegisterRequest adminRegister = RegisterRequest.builder()
                .username("admin_user")
                .password("AdminSecret123!")
                .role(Role.ROLE_ADMIN)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminRegister)))
                .andExpect(status().isCreated());

        MvcResult adminLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin_user", "AdminSecret123!"))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode adminJson = objectMapper.readTree(adminLogin.getResponse().getContentAsString());
        adminToken = "Bearer " + adminJson.get("accessToken").asText();

        // 2. Register and login standard USER
        RegisterRequest userRegister = RegisterRequest.builder()
                .username("regular_user")
                .password("UserSecret123!")
                .role(Role.ROLE_USER)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userRegister)))
                .andExpect(status().isCreated());

        MvcResult userLogin = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("regular_user", "UserSecret123!"))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode userJson = objectMapper.readTree(userLogin.getResponse().getContentAsString());
        userToken = "Bearer " + userJson.get("accessToken").asText();
    }

    @Test
    @DisplayName("Product Lifecycle: RBAC, CRUD, Items, and Pagination")
    void testProductFullLifecycle() throws Exception {
        // 1. Unauthorized access (no token) -> 401
        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));

        // 2. Standard USER attempts to create product -> 403 Forbidden
        ProductCreateRequest newProduct = ProductCreateRequest.builder()
                .productName("MacBook Pro")
                .items(List.of(ItemCreateRequest.builder().quantity(5).build()))
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));

        // 3. ADMIN creates product -> 201 Created
        MvcResult createResult = mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newProduct)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.productName").value("MacBook Pro"))
                .andExpect(jsonPath("$.createdBy").value("admin_user"))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long productId = createdJson.get("id").asLong();

        // 4. Standard USER retrieves product by ID -> 200 OK
        mockMvc.perform(get("/api/v1/products/" + productId)
                        .header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId))
                .andExpect(jsonPath("$.productName").value("MacBook Pro"));

        // 5. Standard USER retrieves product items -> 200 OK
        mockMvc.perform(get("/api/v1/products/" + productId + "/items")
                        .header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].quantity").value(5));

        // 6. Pagination - Create a 2nd product
        ProductCreateRequest secondProduct = ProductCreateRequest.builder()
                .productName("Dell XPS")
                .items(List.of(ItemCreateRequest.builder().quantity(12).build()))
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .header(HttpHeaders.AUTHORIZATION, adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondProduct)))
                .andExpect(status().isCreated());

        // Test pagination parameters
        mockMvc.perform(get("/api/v1/products?page=0&size=10&sort=createdOn,desc")
                        .header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10));

        // 7. ADMIN updates product -> 200 OK
        ProductUpdateRequest updateRequest = ProductUpdateRequest.builder()
                .productName("MacBook Pro M3")
                .build();

        mockMvc.perform(put("/api/v1/products/" + productId)
                        .header(HttpHeaders.AUTHORIZATION, adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("MacBook Pro M3"))
                .andExpect(jsonPath("$.modifiedBy").value("admin_user"))
                .andExpect(jsonPath("$.modifiedOn").exists());

        // 8. ADMIN deletes product -> 204 No Content
        mockMvc.perform(delete("/api/v1/products/" + productId)
                        .header(HttpHeaders.AUTHORIZATION, adminToken))
                .andExpect(status().isNoContent());

        // 9. Verify product is gone -> 404 Not Found
        mockMvc.perform(get("/api/v1/products/" + productId)
                        .header(HttpHeaders.AUTHORIZATION, userToken))
                .andExpect(status().isNotFound());

        // 10. Verify cascading item deletion
        assertEquals(0, itemRepository.findByProductId(productId).size());
    }
}
