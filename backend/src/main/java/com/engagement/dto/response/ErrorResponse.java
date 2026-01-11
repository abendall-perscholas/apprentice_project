package com.engagement.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standardized error response format for all API errors.
 * 
 * This provides a consistent structure that frontend clients can rely on:
 * - timestamp: When the error occurred
 * - status: HTTP status code
 * - error: Error type/name
 * - message: Human-readable description
 * - path: The endpoint that was called
 * - fieldErrors: Validation errors (for 400 responses)
 * 
 * @see com.engagement.exception.GlobalExceptionHandler
 */
public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    List<FieldError> fieldErrors
) {
    /**
     * Represents a single field validation error.
     */
    public record FieldError(
        String field,
        String message,
        Object rejectedValue
    ) {}
    
    /**
     * Factory method for simple error responses (no field errors).
     */
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(
            LocalDateTime.now(),
            status,
            error,
            message,
            path,
            null
        );
    }
    
    /**
     * Factory method for validation error responses.
     */
    public static ErrorResponse withFieldErrors(
            int status, 
            String message, 
            String path,
            List<FieldError> fieldErrors) {
        return new ErrorResponse(
            LocalDateTime.now(),
            status,
            "Validation Failed",
            message,
            path,
            fieldErrors
        );
    }
}
