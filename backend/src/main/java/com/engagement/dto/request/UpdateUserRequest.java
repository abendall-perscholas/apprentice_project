package com.engagement.dto.request;

import jakarta.validation.constraints.Size;

/**
 * Request to update user profile.
 * 
 * All fields are optional - only provided fields are updated.
 * 
 * Used by: PUT /api/users/{id}
 * Role: User themselves OR ADMIN
 */
public record UpdateUserRequest(
    
    @Size(min = 1, max = 100, message = "First name must be 1-100 characters")
    String firstName,
    
    @Size(min = 1, max = 100, message = "Last name must be 1-100 characters")
    String lastName
) {}
