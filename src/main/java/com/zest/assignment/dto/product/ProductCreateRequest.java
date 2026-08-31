package com.zest.assignment.dto.product;

import com.zest.assignment.dto.item.ItemCreateRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Schema(description = "Product creation payload")
public class ProductCreateRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name must not exceed 100 characters")
    @Schema(description = "Name of the product", example = "Laptop")
    private String productName;

    @Valid
    @Schema(description = "List of items associated with this product")
    private List<ItemCreateRequest> items = new ArrayList<>();

    public ProductCreateRequest() {
    }

    public ProductCreateRequest(String productName, List<ItemCreateRequest> items) {
        this.productName = productName;
        this.items = items != null ? items : new ArrayList<>();
    }

    public static ProductCreateRequestBuilder builder() {
        return new ProductCreateRequestBuilder();
    }

    public static class ProductCreateRequestBuilder {
        private String productName;
        private List<ItemCreateRequest> items = new ArrayList<>();

        public ProductCreateRequestBuilder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public ProductCreateRequestBuilder items(List<ItemCreateRequest> items) {
            this.items = items;
            return this;
        }

        public ProductCreateRequest build() {
            return new ProductCreateRequest(productName, items);
        }
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public List<ItemCreateRequest> getItems() {
        return items;
    }

    public void setItems(List<ItemCreateRequest> items) {
        this.items = items;
    }
}
