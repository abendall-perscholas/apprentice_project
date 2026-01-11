package com.engagement.dto.response;

import com.engagement.model.entity.Reward;

import java.time.LocalDateTime;

/**
 * Reward listing response.
 * 
 * Used by: GET /api/rewards, GET /api/rewards/{id}
 */
public record RewardResponse(
    Long id,
    String name,
    String description,
    int pointCost,
    int quantityAvailable,
    String category,
    boolean isActive,
    boolean isAvailable,
    LocalDateTime createdAt
) {
    /**
     * Factory method to create RewardResponse from Reward entity.
     */
    public static RewardResponse from(Reward reward) {
        return new RewardResponse(
            reward.getId(),
            reward.getName(),
            reward.getDescription(),
            reward.getPointCost(),
            reward.getQuantity(),
            reward.getCategory(),
            reward.getIsActive(),
            reward.isAvailable(),
            reward.getCreatedAt()
        );
    }
}
