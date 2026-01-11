package com.engagement.dto.request;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Request to update an existing reward.
 * 
 * All fields are optional - only provided fields are updated.
 * 
 * Used by: PUT /api/rewards/{id}
 * Role: ADMIN only
 */
public record UpdateRewardRequest(
    
    @Size(min = 3, max = 100, message = "Name must be 3-100 characters")
    String name,
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    String description,
    
    @Positive(message = "Point cost must be positive")
    Integer pointCost,
    
    @PositiveOrZero(message = "Quantity cannot be negative")
    Integer quantity,
    
    @Size(max = 50, message = "Category cannot exceed 50 characters")
    String category,
    
    Boolean isActive
) {}
