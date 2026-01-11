package com.engagement.exception;

/**
 * Thrown when a user attempts to spend more points than available.
 * 
 * Returns HTTP 400 Bad Request.
 * 
 * Usage:
 * <pre>
 * if (!user.canAfford(totalPoints)) {
 *     throw new InsufficientPointsException(user.getPointsBalance(), totalPoints);
 * }
 * </pre>
 */
public class InsufficientPointsException extends EngagementException {
    
    private final int currentBalance;
    private final int requestedAmount;
    
    public InsufficientPointsException(int currentBalance, int requestedAmount) {
        super(String.format(
                "Insufficient points. Current balance: %d, Requested: %d",
                currentBalance, requestedAmount
        ));
        this.currentBalance = currentBalance;
        this.requestedAmount = requestedAmount;
    }
    
    @Override
    public int getStatusCode() {
        return 400;
    }
    
    public int getCurrentBalance() {
        return currentBalance;
    }
    
    public int getRequestedAmount() {
        return requestedAmount;
    }
}
