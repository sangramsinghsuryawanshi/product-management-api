package com.zest.assignment.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "Product details response payload")
public class ProductResponse {

    @Schema(description = "Unique product identifier", example = "1")
    private Long id;

    @Schema(description = "Name of the product", example = "Laptop")
    private String productName;

    @Schema(description = "User who created the product", example = "admin")
    private String createdBy;

    @Schema(description = "Timestamp when the product was created", example = "2026-08-31T20:30:00Z")
    private Instant createdOn;

    @Schema(description = "User who last modified the product", example = "admin")
    private String modifiedBy;

    @Schema(description = "Timestamp when the product was last modified", example = "2026-08-31T21:00:00Z")
    private Instant modifiedOn;

    public ProductResponse() {
    }

    public ProductResponse(Long id, String productName, String createdBy, Instant createdOn, String modifiedBy, Instant modifiedOn) {
        this.id = id;
        this.productName = productName;
        this.createdBy = createdBy;
        this.createdOn = createdOn;
        this.modifiedBy = modifiedBy;
        this.modifiedOn = modifiedOn;
    }

    public static ProductResponseBuilder builder() {
        return new ProductResponseBuilder();
    }

    public static class ProductResponseBuilder {
        private Long id;
        private String productName;
        private String createdBy;
        private Instant createdOn;
        private String modifiedBy;
        private Instant modifiedOn;

        public ProductResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ProductResponseBuilder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public ProductResponseBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public ProductResponseBuilder createdOn(Instant createdOn) {
            this.createdOn = createdOn;
            return this;
        }

        public ProductResponseBuilder modifiedBy(String modifiedBy) {
            this.modifiedBy = modifiedBy;
            return this;
        }

        public ProductResponseBuilder modifiedOn(Instant modifiedOn) {
            this.modifiedOn = modifiedOn;
            return this;
        }

        public ProductResponse build() {
            return new ProductResponse(id, productName, createdBy, createdOn, modifiedBy, modifiedOn);
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getCreatedOn() {
        return createdOn;
    }

    public void setCreatedOn(Instant createdOn) {
        this.createdOn = createdOn;
    }

    public String getModifiedBy() {
        return modifiedBy;
    }

    public void setModifiedBy(String modifiedBy) {
        this.modifiedBy = modifiedBy;
    }

    public Instant getModifiedOn() {
        return modifiedOn;
    }

    public void setModifiedOn(Instant modifiedOn) {
        this.modifiedOn = modifiedOn;
    }
}
