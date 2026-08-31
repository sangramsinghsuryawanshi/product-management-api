package com.zest.assignment.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Product update payload")
public class ProductUpdateRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name must not exceed 100 characters")
    @Schema(description = "Updated name of the product", example = "Gaming Laptop")
    private String productName;

    public ProductUpdateRequest() {
    }

    public ProductUpdateRequest(String productName) {
        this.productName = productName;
    }

    public static ProductUpdateRequestBuilder builder() {
        return new ProductUpdateRequestBuilder();
    }

    public static class ProductUpdateRequestBuilder {
        private String productName;

        public ProductUpdateRequestBuilder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public ProductUpdateRequest build() {
            return new ProductUpdateRequest(productName);
        }
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }
}
