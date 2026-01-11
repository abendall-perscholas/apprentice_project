package com.engagement.exception;

/**
 * Thrown when attempting to order a reward that is not available.
 * 
 * Returns HTTP 400 Bad Request.
 * 
 * Usage:
 * <pre>
 * if (!reward.isAvailable()) {
 *     throw new RewardUnavailableException(reward.getName());
 * }
 * </pre>
 */
public class RewardUnavailableException extends EngagementException {
    
    private final String rewardName;
    
    public RewardUnavailableException(String rewardName) {
        super("Reward is not available: " + rewardName);
        this.rewardName = rewardName;
    }
    
    @Override
    public int getStatusCode() {
        return 400;
    }
    
    public String getRewardName() {
        return rewardName;
    }
}
