package com.engagement.model.enums;

/**
 * Types of points transactions in the system.
 * 
 * Used by PointsLedger to categorize transactions.
 */
public enum TransactionType {
    /**
     * Points awarded by an admin.
     */
    AWARD,
    
    /**
     * Points spent on an order.
     */
    REDEMPTION,
    
    /**
     * Points refunded from a cancelled order.
     */
    REFUND,
    
    /**
     * Manual adjustment (correction, bonus, etc.).
     */
    ADJUSTMENT
}
