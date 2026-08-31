package com.zest.assignment.dto.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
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
}
