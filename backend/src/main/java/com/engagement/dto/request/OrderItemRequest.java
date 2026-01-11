package com.engagement.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Single item within an order request.
 * 
 * Used as part of CreateOrderRequest.
 */
public record OrderItemRequest(
    
    @NotNull(message = "Reward ID is required")
    Long rewardId,
    
    @Positive(message = "Quantity must be at least 1")
    @Max(value = 5, message = "Cannot order more than 5 of the same item")
    int quantity
) {}
