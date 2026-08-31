package com.zest.assignment.service;

import com.zest.assignment.dto.common.PagedResponse;
import com.zest.assignment.dto.product.ProductCreateRequest;
import com.zest.assignment.dto.product.ProductResponse;
import com.zest.assignment.dto.product.ProductUpdateRequest;
import com.zest.assignment.entity.Product;
import com.zest.assignment.exception.ResourceNotFoundException;
import com.zest.assignment.mapper.ProductMapper;
import com.zest.assignment.repository.ProductRepository;
import com.zest.assignment.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional
    public ProductResponse createProduct(ProductCreateRequest request) {
        String currentUsername = SecurityUtils.getCurrentUsername();
        Product product = productMapper.toEntity(request, currentUsername);
        Product savedProduct = productRepository.save(product);
        log.info("Product created with id: {} by user: {}", savedProduct.getId(), currentUsername);
        return productMapper.toResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return productMapper.toResponse(product);
    }

    @Transactional(readOnly = true)
    public PagedResponse<ProductResponse> getProductsPaged(Pageable pageable) {
        Page<ProductResponse> pagedProducts = productRepository.findAll(pageable)
                .map(productMapper::toResponse);
        return PagedResponse.from(pagedProducts);
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        String currentUsername = SecurityUtils.getCurrentUsername();
        product.setProductName(request.getProductName().trim());
        product.setModifiedBy(currentUsername);
        product.setModifiedOn(Instant.now());

        Product updatedProduct = productRepository.save(product);
        log.info("Product updated with id: {} by user: {}", updatedProduct.getId(), currentUsername);
        return productMapper.toResponse(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        productRepository.delete(product);
        log.info("Product deleted with id: {}", id);
    }
}
