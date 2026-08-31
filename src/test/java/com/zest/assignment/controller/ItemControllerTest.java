package com.zest.assignment.controller;

import com.zest.assignment.dto.item.ItemResponse;
import com.zest.assignment.exception.ResourceNotFoundException;
import com.zest.assignment.security.CustomAccessDeniedHandler;
import com.zest.assignment.security.CustomUserDetailsService;
import com.zest.assignment.security.JwtAuthenticationEntryPoint;
import com.zest.assignment.security.JwtService;
import com.zest.assignment.service.ItemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ItemController.class)
@AutoConfigureMockMvc(addFilters = false)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @MockBean
    private JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    @MockBean
    private CustomAccessDeniedHandler customAccessDeniedHandler;

    @Test
    @DisplayName("GET /api/v1/products/{id}/items - 200 OK with items list")
    void shouldGetItemsSuccessfully() throws Exception {
        ItemResponse item = ItemResponse.builder()
                .id(1L)
                .quantity(10)
                .build();

        when(itemService.getItemsByProductId(1L)).thenReturn(List.of(item));

        mockMvc.perform(get("/api/v1/products/1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].quantity").value(10));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id}/items - 404 Not Found when product does not exist")
    void shouldReturn404WhenProductNotFound() throws Exception {
        when(itemService.getItemsByProductId(999L))
                .thenThrow(new ResourceNotFoundException("Product not found with id: 999"));

        mockMvc.perform(get("/api/v1/products/999/items"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
