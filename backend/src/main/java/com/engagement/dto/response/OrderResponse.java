package com.engagement.dto.response;

import com.engagement.model.entity.Order;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Order summary with items.
 * 
 * Used by: GET /api/orders, GET /api/orders/{id}
 */
public record OrderResponse(
    Long id,
    Long userId,
    String userName,
    int totalPoints,
    String status,
    List<OrderItemResponse> items,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
    /**
     * Factory method to create OrderResponse from Order entity.
     */
    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.getId(),
            order.getUser().getId(),
            order.getUser().getFullName(),
            order.getTotalPoints(),
            order.getStatus().name(),
            order.getItems().stream()
                .map(OrderItemResponse::from)
                .toList(),
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }
}
