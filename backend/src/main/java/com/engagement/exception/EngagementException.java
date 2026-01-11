package com.engagement.exception;

/**
 * Base exception for all platform-specific exceptions.
 * 
 * All custom exceptions extend this class and provide:
 * - A meaningful message for the client
 * - An HTTP status code
 * 
 * @see GlobalExceptionHandler
 */
public abstract class EngagementException extends RuntimeException {
    
    public EngagementException(String message) {
        super(message);
    }
    
    public EngagementException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * Returns the HTTP status code for this exception.
     * Subclasses must implement this to define their response code.
     */
    public abstract int getStatusCode();
}
