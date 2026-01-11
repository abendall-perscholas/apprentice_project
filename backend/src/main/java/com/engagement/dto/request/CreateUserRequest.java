package com.engagement.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request to create a new employee (admin operation).
 * 
 * Used by: POST /api/users
 * Role: ADMIN only
 * 
 * Design Note: This DTO has the same fields as RegisterRequest currently.
 * They are kept separate because:
 * 1. Different security contexts (admin vs public)
 * 2. Admin creation may gain fields like initialPoints, role, department
 * 3. Registration may require captcha, terms acceptance, etc.
 * 
 * When fields diverge, each DTO can evolve independently.
 * 
 * @see RegisterRequest for public self-registration
 */
public record CreateUserRequest(
    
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
