package com.zest.assignment.dto.item;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Item creation payload")
public class ItemCreateRequest {

    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be a positive integer")
    @Schema(description = "Quantity of the item", example = "10")
    private Integer quantity;
}
