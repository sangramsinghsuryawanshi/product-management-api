package com.zest.assignment.service;

import com.zest.assignment.dto.common.PagedResponse;
import com.zest.assignment.dto.item.ItemCreateRequest;
import com.zest.assignment.dto.product.ProductCreateRequest;
import com.zest.assignment.dto.product.ProductResponse;
import com.zest.assignment.dto.product.ProductUpdateRequest;
import com.zest.assignment.entity.Item;
import com.zest.assignment.entity.Product;
import com.zest.assignment.exception.ResourceNotFoundException;
import com.zest.assignment.mapper.ItemMapper;
import com.zest.assignment.mapper.ProductMapper;
import com.zest.assignment.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Spy
    private ItemMapper itemMapper = new ItemMapper();

    @Spy
    private ProductMapper productMapper = new ProductMapper(new ItemMapper());

    @InjectMocks
    private ProductService productService;

    private Product testProduct;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .productName("Laptop")
                .createdBy("admin")
                .createdOn(Instant.now())
                .items(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("Should create product with items successfully")
    void shouldCreateProduct() {
        ProductCreateRequest request = ProductCreateRequest.builder()
                .productName("Laptop")
                .items(List.of(ItemCreateRequest.builder().quantity(10).build()))
                .build();

        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(1L);
            return p;
        });

        ProductResponse response = productService.createProduct(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Laptop", response.getProductName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should retrieve existing product by ID")
    void shouldGetProductById() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        ProductResponse response = productService.getProductById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Laptop", response.getProductName());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException for non-existing product")
    void shouldThrowWhenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
    }

    @Test
    @DisplayName("Should return paginated products")
    void shouldGetProductsPaged() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> page = new PageImpl<>(List.of(testProduct), pageable, 1);

        when(productRepository.findAll(pageable)).thenReturn(page);

        PagedResponse<ProductResponse> response = productService.getProductsPaged(pageable);

        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());
        assertEquals("Laptop", response.getContent().get(0).getProductName());
    }

    @Test
    @DisplayName("Should update existing product")
    void shouldUpdateProduct() {
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .productName("Gaming Laptop")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.updateProduct(1L, request);

        assertNotNull(response);
        assertEquals("Gaming Laptop", response.getProductName());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw when updating missing product")
    void shouldThrowWhenUpdatingMissingProduct() {
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .productName("Gaming Laptop")
                .build();

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.updateProduct(999L, request));
    }

    @Test
    @DisplayName("Should delete existing product")
    void shouldDeleteProduct() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        productService.deleteProduct(1L);

        verify(productRepository).delete(testProduct);
    }

    @Test
    @DisplayName("Should throw when deleting missing product")
    void shouldThrowWhenDeletingMissingProduct() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.deleteProduct(999L));
    }
}
