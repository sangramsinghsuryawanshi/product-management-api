package com.zest.assignment.mapper;

import com.zest.assignment.dto.product.ProductCreateRequest;
import com.zest.assignment.dto.product.ProductResponse;
import com.zest.assignment.entity.Product;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class ProductMapper {

    private final ItemMapper itemMapper;

    public ProductMapper(ItemMapper itemMapper) {
        this.itemMapper = itemMapper;
    }

    public Product toEntity(ProductCreateRequest request, String createdBy) {
        if (request == null) {
            return null;
        }

        Product product = Product.builder()
                .productName(request.getProductName().trim())
                .createdBy(createdBy)
                .items(new ArrayList<>())
                .build();

        if (request.getItems() != null) {
            request.getItems().forEach(itemRequest -> {
                product.addItem(itemMapper.toEntity(itemRequest, product));
            });
        }

        return product;
    }

    public ProductResponse toResponse(Product product) {
        if (product == null) {
            return null;
        }

        return ProductResponse.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .createdBy(product.getCreatedBy())
                .createdOn(product.getCreatedOn())
                .modifiedBy(product.getModifiedBy())
                .modifiedOn(product.getModifiedOn())
                .build();
    }
}
