package com.engagement.exception;

import com.engagement.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Global exception handler for all REST controllers.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.5: Exception Handling
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This class demonstrates centralized exception handling using Spring's
 * @RestControllerAdvice annotation.
 * 
 * Key Concepts:
 * 
 * 1. @RestControllerAdvice (Lesson 309.5)
 *    - Combines @ControllerAdvice + @ResponseBody
 *    - Intercepts exceptions from ALL @RestController classes
 *    - Scope: By default scans entire application context
 *    - Can be narrowed: @RestControllerAdvice(basePackages = "com.engagement.controller")
 * 
 * 2. @ExceptionHandler Method Resolution (Lesson 309.5)
 *    - Most specific exception type wins
 *    - EngagementException handlers are checked before Exception
 *    - Order of methods in file doesn't matter - specificity does
 * 
 * 3. Consistent Error Response Pattern (Lesson 310.1 - REST)
 *    - Always return ErrorResponse DTO, never raw exceptions
 *    - Include: timestamp, status, message, path
 *    - For validation: include field-level errors
 * 
 * Teaching Points:
 * - Never expose stack traces in production (security risk)
 * - Log exceptions for debugging, return sanitized response to client
 * - Use appropriate HTTP status codes (400, 401, 403, 404, 500)
 * 
 * @see ErrorResponse
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * Handle all platform-specific business exceptions.
     * 
     * These are expected exceptions with defined status codes.
     */
    @ExceptionHandler(EngagementException.class)
    public ResponseEntity<ErrorResponse> handleEngagementException(
            EngagementException ex,
            HttpServletRequest request) {
        
        log.warn("Business exception: {} - {}", 
                ex.getClass().getSimpleName(), ex.getMessage());
        
        ErrorResponse error = ErrorResponse.of(
                ex.getStatusCode(),
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                request.getRequestURI()
        );
        
        return ResponseEntity
                .status(ex.getStatusCode())
                .body(error);
    }
    
    /**
     * Handle Bean Validation errors from @Valid.
     * 
     * Extracts field-level errors for detailed client feedback.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        BindingResult bindingResult = ex.getBindingResult();
        
        List<ErrorResponse.FieldError> fieldErrors = bindingResult
                .getFieldErrors()
                .stream()
                .map(fe -> new ErrorResponse.FieldError(
                        fe.getField(),
                        fe.getDefaultMessage(),
                        fe.getRejectedValue()
                ))
                .toList();
        
        log.warn("Validation failed on {}: {} error(s)", 
                request.getRequestURI(), fieldErrors.size());
        
        ErrorResponse error = ErrorResponse.withFieldErrors(
                400,
                "Validation failed for " + fieldErrors.size() + " field(s)",
                request.getRequestURI(),
                fieldErrors
        );
        
        return ResponseEntity.badRequest().body(error);
    }
    
    /**
     * Handle Spring Security access denied (403).
     * 
     * Thrown when user is authenticated but lacks required permissions.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {
        
        log.warn("Access denied: {} to {}", 
                request.getRemoteUser(), request.getRequestURI());
        
        ErrorResponse error = ErrorResponse.of(
                403,
                "Forbidden",
                "You don't have permission to access this resource",
                request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }
    
    /**
     * Handle authentication failures (401).
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex,
            HttpServletRequest request) {
        
        log.warn("Authentication failed: {}", request.getRequestURI());
        
        ErrorResponse error = ErrorResponse.of(
                401,
                "Unauthorized",
                "Invalid email or password",
                request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }
    
    /**
     * Handle illegal argument exceptions (400).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request) {
        
        log.warn("Illegal argument: {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.of(
                400,
                "Bad Request",
                ex.getMessage(),
                request.getRequestURI()
        );
        
        return ResponseEntity.badRequest().body(error);
    }
    
    /**
     * Catch-all handler for unexpected exceptions (500).
     * 
     * Logs full stack trace for debugging but returns generic message to client.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {
        
        // Log the full stack trace for debugging
        log.error("Unexpected error on {}: {}", 
                request.getRequestURI(), ex.getMessage(), ex);
        
        // Don't expose internal details to client
        ErrorResponse error = ErrorResponse.of(
                500,
                "Internal Server Error",
                "An unexpected error occurred. Please try again later.",
                request.getRequestURI()
        );
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
