package com.engagement.dto.response;

/**
 * Simple message response for operations that don't return data.
 * 
 * Used by: DELETE operations, status updates, etc.
 */
public record MessageResponse(
    String message,
    boolean success
) {
    /**
     * Factory method for success messages.
     */
    public static MessageResponse success(String message) {
        return new MessageResponse(message, true);
    }
    
    /**
     * Factory method for failure messages.
     */
    public static MessageResponse failure(String message) {
        return new MessageResponse(message, false);
    }
}
