package com.zest.assignment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zest.assignment.dto.common.PagedResponse;
import com.zest.assignment.dto.item.ItemCreateRequest;
import com.zest.assignment.dto.product.ProductCreateRequest;
import com.zest.assignment.dto.product.ProductResponse;
import com.zest.assignment.dto.product.ProductUpdateRequest;
import com.zest.assignment.exception.ResourceNotFoundException;
import com.zest.assignment.security.CustomAccessDeniedHandler;
import com.zest.assignment.security.CustomUserDetailsService;
import com.zest.assignment.security.JwtAuthenticationEntryPoint;
import com.zest.assignment.security.JwtService;
import com.zest.assignment.service.ProductService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProductController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService productService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private CustomAccessDeniedHandler customAccessDeniedHandler;

    @Test
    @DisplayName("POST /api/v1/products - 201 Created on valid product create request")
    void shouldCreateProductSuccessfully() throws Exception {
        ProductCreateRequest request = ProductCreateRequest.builder()
                .productName("Laptop")
                .items(List.of(ItemCreateRequest.builder().quantity(10).build()))
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .productName("Laptop")
                .createdBy("admin")
                .createdOn(Instant.now())
                .build();

        when(productService.createProduct(any(ProductCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productName").value("Laptop"))
                .andExpect(jsonPath("$.createdBy").value("admin"));
    }

    @Test
    @DisplayName("POST /api/v1/products - 400 Bad Request on invalid create request (blank name / negative qty)")
    void shouldFailValidationOnBlankName() throws Exception {
        ProductCreateRequest request = ProductCreateRequest.builder()
                .productName("") // blank
                .items(List.of(ItemCreateRequest.builder().quantity(-5).build())) // negative quantity
                .build();

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.productName").exists())
                .andExpect(jsonPath("$.errors['items[0].quantity']").exists());
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - 200 OK on existing product")
    void shouldGetProductById() throws Exception {
        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .productName("Laptop")
                .createdBy("admin")
                .createdOn(Instant.now())
                .build();

        when(productService.getProductById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.productName").value("Laptop"));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - 404 Not Found on missing product")
    void shouldReturn404WhenProductNotFound() throws Exception {
        when(productService.getProductById(999L))
                .thenThrow(new ResourceNotFoundException("Product not found with id: 999"));

        mockMvc.perform(get("/api/v1/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Product not found with id: 999"));
    }

    @Test
    @DisplayName("GET /api/v1/products - 200 OK with paginated list")
    void shouldGetProductsPaged() throws Exception {
        ProductResponse product = ProductResponse.builder()
                .id(1L)
                .productName("Laptop")
                .createdBy("admin")
                .createdOn(Instant.now())
                .build();

        PagedResponse<ProductResponse> pagedResponse = PagedResponse.<ProductResponse>builder()
                .content(List.of(product))
                .pageNumber(0)
                .pageSize(10)
                .totalElements(1)
                .totalPages(1)
                .first(true)
                .last(true)
                .build();

        when(productService.getProductsPaged(any(Pageable.class))).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/v1/products?page=0&size=10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pageNumber").value(0))
                .andExpect(jsonPath("$.pageSize").value(10))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].productName").value("Laptop"));
    }

    @Test
    @DisplayName("PUT /api/v1/products/{id} - 200 OK on valid update")
    void shouldUpdateProductSuccessfully() throws Exception {
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .productName("Gaming Laptop")
                .build();

        ProductResponse response = ProductResponse.builder()
                .id(1L)
                .productName("Gaming Laptop")
                .createdBy("admin")
                .modifiedBy("admin")
                .modifiedOn(Instant.now())
                .build();

        when(productService.updateProduct(eq(1L), any(ProductUpdateRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productName").value("Gaming Laptop"))
                .andExpect(jsonPath("$.modifiedBy").value("admin"));
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} - 204 No Content on delete")
    void shouldDeleteProductSuccessfully() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/v1/products/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/v1/products/{id} - 404 Not Found when product missing")
    void shouldReturn404OnDeleteMissingProduct() throws Exception {
        doThrow(new ResourceNotFoundException("Product not found with id: 999"))
                .when(productService).deleteProduct(999L);

        mockMvc.perform(delete("/api/v1/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
