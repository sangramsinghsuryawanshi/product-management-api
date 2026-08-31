package com.zest.assignment.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Schema(description = "Validation failure response containing field-level errors")
public class ValidationErrorResponse extends ErrorResponse {

    @Schema(description = "Field-level validation error messages")
    private Map<String, String> errors;
}
