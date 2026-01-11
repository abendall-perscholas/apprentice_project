package com.engagement.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Registration request for new users (self-registration or admin creation).
 * 
 * Used by:
 * - POST /api/auth/register (public self-registration)
 * - POST /api/users (admin creating employee - via CreateUserRequest alias)
 * 
 * Note: This is the canonical DTO for user creation. CreateUserRequest
 * is simply an alias for clarity in admin-only endpoints.
 * 
 * Design Decision: Rather than duplicating validation rules across
 * two identical DTOs, we use one source of truth. If the admin endpoint
 * needs different fields (e.g., initial points, role assignment), create
 * a separate DTO at that time.
 */
public record RegisterRequest(
    
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    String email,
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be 8-100 characters")
    String password,
    
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100, message = "First name must be 1-100 characters")
    String firstName,
    
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100, message = "Last name must be 1-100 characters")
    String lastName
) {}
