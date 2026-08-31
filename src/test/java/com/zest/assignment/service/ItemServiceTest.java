package com.zest.assignment.service;

import com.zest.assignment.dto.item.ItemResponse;
import com.zest.assignment.entity.Item;
import com.zest.assignment.entity.Product;
import com.zest.assignment.exception.ResourceNotFoundException;
import com.zest.assignment.mapper.ItemMapper;
import com.zest.assignment.repository.ItemRepository;
import com.zest.assignment.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ProductRepository productRepository;

    @Spy
    private ItemMapper itemMapper = new ItemMapper();

    @InjectMocks
    private ItemService itemService;

    private Product testProduct;
    private Item testItem;

    @BeforeEach
    void setUp() {
        testProduct = Product.builder()
                .id(1L)
                .productName("Laptop")
                .createdBy("admin")
                .createdOn(Instant.now())
                .build();

        testItem = Item.builder()
                .id(10L)
                .product(testProduct)
                .quantity(5)
                .build();
    }

    @Test
    @DisplayName("Should return list of items for valid product ID")
    void shouldGetItemsByProductId() {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findByProductId(1L)).thenReturn(List.of(testItem));

        List<ItemResponse> items = itemService.getItemsByProductId(1L);

        assertNotNull(items);
        assertEquals(1, items.size());
        assertEquals(10L, items.get(0).getId());
        assertEquals(5, items.get(0).getQuantity());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product does not exist")
    void shouldThrowWhenProductNotFound() {
        when(productRepository.existsById(999L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> itemService.getItemsByProductId(999L));
    }
}
