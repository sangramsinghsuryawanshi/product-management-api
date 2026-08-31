package com.zest.assignment.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

@Schema(description = "Validation failure response containing field-level errors")
public class ValidationErrorResponse {

    @Schema(description = "Timestamp when the error occurred", example = "2026-08-31T20:30:00Z")
    private Instant timestamp = Instant.now();

    @Schema(description = "HTTP status code", example = "400")
    private int status;

    @Schema(description = "HTTP error title", example = "Validation Failed")
    private String error;

    @Schema(description = "Detailed error message", example = "Request validation failed")
    private String message;

    @Schema(description = "API request path", example = "/api/v1/products")
    private String path;

    @Schema(description = "Field-level validation error messages")
    private Map<String, String> errors;

    public ValidationErrorResponse() {
        this.timestamp = Instant.now();
    }

    public ValidationErrorResponse(Instant timestamp, int status, String error, String message, String path, Map<String, String> errors) {
        this.timestamp = timestamp != null ? timestamp : Instant.now();
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.errors = errors;
    }

    public static ValidationErrorResponseBuilder builder() {
        return new ValidationErrorResponseBuilder();
    }

    public static class ValidationErrorResponseBuilder {
        private Instant timestamp = Instant.now();
        private int status;
        private String error;
        private String message;
        private String path;
        private Map<String, String> errors;

        public ValidationErrorResponseBuilder timestamp(Instant timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public ValidationErrorResponseBuilder status(int status) {
            this.status = status;
            return this;
        }

        public ValidationErrorResponseBuilder error(String error) {
            this.error = error;
            return this;
        }

        public ValidationErrorResponseBuilder message(String message) {
            this.message = message;
            return this;
        }

        public ValidationErrorResponseBuilder path(String path) {
            this.path = path;
            return this;
        }

        public ValidationErrorResponseBuilder errors(Map<String, String> errors) {
            this.errors = errors;
            return this;
        }

        public ValidationErrorResponse build() {
            return new ValidationErrorResponse(timestamp, status, error, message, path, errors);
        }
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public Map<String, String> getErrors() {
        return errors;
    }

    public void setErrors(Map<String, String> errors) {
        this.errors = errors;
    }
}
