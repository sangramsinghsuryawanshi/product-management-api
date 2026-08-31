package com.zest.assignment.dto.product;

import com.zest.assignment.dto.item.ItemCreateRequest;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Product creation payload")
public class ProductCreateRequest {

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Product name must not exceed 100 characters")
    @Schema(description = "Name of the product", example = "Laptop")
    private String productName;

    @Valid
    @Schema(description = "List of items associated with this product")
    @Builder.Default
    private List<ItemCreateRequest> items = new ArrayList<>();
}
