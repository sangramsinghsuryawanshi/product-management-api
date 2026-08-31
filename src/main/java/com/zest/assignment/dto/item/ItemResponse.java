package com.zest.assignment.dto.item;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Item response payload")
public class ItemResponse {

    @Schema(description = "Unique item identifier", example = "1")
    private Long id;

    @Schema(description = "Quantity of the item", example = "10")
    private Integer quantity;

    public ItemResponse() {
    }

    public ItemResponse(Long id, Integer quantity) {
        this.id = id;
        this.quantity = quantity;
    }

    public static ItemResponseBuilder builder() {
        return new ItemResponseBuilder();
    }

    public static class ItemResponseBuilder {
        private Long id;
        private Integer quantity;

        public ItemResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ItemResponseBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public ItemResponse build() {
            return new ItemResponse(id, quantity);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
