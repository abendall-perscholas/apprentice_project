package com.engagement.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Request to award points to an employee.
 * 
 * Used by: POST /api/points/award
 * Role: ADMIN only
 */
public record AwardPointsRequest(
    
    @NotNull(message = "User ID is required")
    Long userId,
    
    @Positive(message = "Points must be positive")
    @Max(value = 10000, message = "Cannot award more than 10,000 points at once")
    int points,
    
    @NotBlank(message = "Reason is required")
    @Size(min = 10, max = 500, message = "Reason must be 10-500 characters")
    String reason
) {}
