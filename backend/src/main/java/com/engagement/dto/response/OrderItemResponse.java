package com.engagement.dto.response;

import com.engagement.model.entity.OrderItem;

/**
 * Single item within an order response.
 * 
 * Includes reward details at time of purchase.
 */
public record OrderItemResponse(
    Long id,
    Long rewardId,
    String rewardName,
    int quantity,
    int pointsEach,
    int subtotal
) {
    /**
     * Factory method to create OrderItemResponse from OrderItem entity.
     */
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
            item.getId(),
            item.getReward().getId(),
            item.getReward().getName(),
            item.getQuantity(),
            item.getPointsEach(),
            item.getQuantity() * item.getPointsEach()
        );
    }
}
