package com.engagement.model.enums;

/**
 * Order status enumeration representing the lifecycle of an order.
 * 
 * Valid transitions:
 * PENDING → APPROVED | CANCELLED
 * APPROVED → SHIPPED | CANCELLED  
 * SHIPPED → DELIVERED
 * DELIVERED → (terminal state)
 * CANCELLED → (terminal state)
 */
public enum OrderStatus {
    PENDING,
    APPROVED,
    SHIPPED,
    DELIVERED,
    CANCELLED;
    
    /**
     * Check if the order can transition to a new status.
     * 
     * @param newStatus The target status
     * @return true if the transition is valid
     */
    public boolean canTransitionTo(OrderStatus newStatus) {
        return switch (this) {
            case PENDING -> newStatus == APPROVED || newStatus == CANCELLED;
            case APPROVED -> newStatus == SHIPPED || newStatus == CANCELLED;
            case SHIPPED -> newStatus == DELIVERED;
            case DELIVERED, CANCELLED -> false; // Terminal states
        };
    }
    
    /**
     * Check if this is a terminal (final) state.
     * 
     * @return true if no further transitions are allowed
     */
    public boolean isTerminal() {
        return this == DELIVERED || this == CANCELLED;
    }
}
