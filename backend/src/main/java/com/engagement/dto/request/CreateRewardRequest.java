package com.engagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Request to create a new reward.
 * 
 * Used by: POST /api/rewards
 * Role: ADMIN only
 */
public record CreateRewardRequest(
    
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100, message = "Name must be 3-100 characters")
    String name,
    
    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    String description,
    
    @Positive(message = "Point cost must be positive")
    int pointCost,
    
    @PositiveOrZero(message = "Quantity cannot be negative")
    int quantity,
    
    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category cannot exceed 50 characters")
    String category
) {}
