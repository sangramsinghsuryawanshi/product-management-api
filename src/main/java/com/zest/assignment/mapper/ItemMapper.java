package com.zest.assignment.mapper;

import com.zest.assignment.dto.item.ItemCreateRequest;
import com.zest.assignment.dto.item.ItemResponse;
import com.zest.assignment.entity.Item;
import com.zest.assignment.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ItemMapper {

    public Item toEntity(ItemCreateRequest request, Product product) {
        if (request == null) {
            return null;
        }
        return Item.builder()
                .product(product)
                .quantity(request.getQuantity())
                .build();
    }

    public ItemResponse toResponse(Item item) {
        if (item == null) {
            return null;
        }
        return ItemResponse.builder()
                .id(item.getId())
                .quantity(item.getQuantity())
                .build();
    }
}
