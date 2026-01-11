package com.engagement.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Request to place a new order.
 * 
 * Used by: POST /api/orders
 * Role: EMPLOYEE only
 */
public record CreateOrderRequest(
    
    @NotEmpty(message = "Order must contain at least one item")
    @Size(max = 10, message = "Cannot order more than 10 different items at once")
    List<@Valid OrderItemRequest> items
) {}
