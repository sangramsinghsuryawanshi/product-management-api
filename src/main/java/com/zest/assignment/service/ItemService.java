package com.zest.assignment.service;

import com.zest.assignment.dto.item.ItemResponse;
import com.zest.assignment.exception.ResourceNotFoundException;
import com.zest.assignment.mapper.ItemMapper;
import com.zest.assignment.repository.ItemRepository;
import com.zest.assignment.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final ProductRepository productRepository;
    private final ItemMapper itemMapper;

    public ItemService(ItemRepository itemRepository, ProductRepository productRepository, ItemMapper itemMapper) {
        this.itemRepository = itemRepository;
        this.productRepository = productRepository;
        this.itemMapper = itemMapper;
    }

    @Transactional(readOnly = true)
    public List<ItemResponse> getItemsByProductId(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        return itemRepository.findByProductId(productId).stream()
                .map(itemMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<ItemResponse> getItemsByProductIdPaged(Long productId, Pageable pageable) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with id: " + productId);
        }
        return itemRepository.findByProductId(productId, pageable)
                .map(itemMapper::toResponse);
    }
}
