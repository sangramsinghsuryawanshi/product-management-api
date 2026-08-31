package com.zest.assignment.dto.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Item creation payload")
public class ItemCreateRequest {

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be a positive integer")
    @Schema(description = "Quantity of the item", example = "10")
    private Integer quantity;

    public ItemCreateRequest() {
    }

    public ItemCreateRequest(Integer quantity) {
        this.quantity = quantity;
    }

    public static ItemCreateRequestBuilder builder() {
        return new ItemCreateRequestBuilder();
    }

    public static class ItemCreateRequestBuilder {
        private Integer quantity;

        public ItemCreateRequestBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public ItemCreateRequest build() {
            return new ItemCreateRequest(quantity);
        }
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
