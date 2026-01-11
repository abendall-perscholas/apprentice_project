package com.engagement.exception;

/**
 * Thrown when attempting to order more items than available in stock.
 * 
 * Returns HTTP 400 Bad Request.
 * 
 * Usage:
 * <pre>
 * if (reward.getQuantity() < requestedQuantity) {
 *     throw new InsufficientStockException(reward.getName(), reward.getQuantity());
 * }
 * </pre>
 */
public class InsufficientStockException extends EngagementException {
    
    private final String rewardName;
    private final int availableQuantity;
    
    public InsufficientStockException(String rewardName, int availableQuantity) {
        super(String.format(
                "Insufficient stock for '%s'. Available: %d",
                rewardName, availableQuantity
        ));
        this.rewardName = rewardName;
        this.availableQuantity = availableQuantity;
    }
    
    @Override
    public int getStatusCode() {
        return 400;
    }
    
    public String getRewardName() {
        return rewardName;
    }
    
    public int getAvailableQuantity() {
        return availableQuantity;
    }
}
