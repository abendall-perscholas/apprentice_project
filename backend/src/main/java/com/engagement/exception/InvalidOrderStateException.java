package com.engagement.exception;

/**
 * Thrown when an order state transition is not allowed.
 * 
 * Returns HTTP 400 Bad Request.
 * 
 * Usage:
 * <pre>
 * if (!order.canBeCancelled()) {
 *     throw new InvalidOrderStateException(
 *         "Cannot cancel order in state: " + order.getStatus()
 *     );
 * }
 * </pre>
 */
public class InvalidOrderStateException extends EngagementException {
    
    public InvalidOrderStateException(String message) {
        super(message);
    }
    
    @Override
    public int getStatusCode() {
        return 400;
    }
}
