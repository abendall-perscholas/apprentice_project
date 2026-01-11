package com.engagement.dto.response;

import com.engagement.model.entity.User;

import java.time.LocalDateTime;

/**
 * User profile response DTO.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 309.2: DTOs & Data Validation
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This record demonstrates the Response DTO pattern.
 * 
 * Key Concepts:
 * 
 * 1. Java Record (Lesson 309.2)
 *    - Immutable data carrier (all fields final)
 *    - Auto-generates: constructor, getters, equals(), hashCode(), toString()
 *    - Perfect for DTOs - concise and safe
 * 
 * 2. Why Response DTOs? (Lesson 309.2)
 *    - NEVER expose entities directly to API
 *    - Excludes sensitive data (passwordHash)
 *    - Flattens nested objects (role.name() -> String)
 *    - Adds computed fields (fullName)
 *    - Decouples API contract from database schema
 * 
 * 3. Factory Method Pattern (Lesson 309.2)
 *    - from(Entity) creates DTO from entity
 *    - Keeps conversion logic in one place
 *    - Easy to test and maintain
 * 
 * Security Best Practice:
 * - Notice passwordHash is NOT included
 * - Internal fields (createdAt, updatedAt) can be included selectively
 * - Consider separate DTOs for different audiences (admin vs user view)
 * 
 * @see User
 * ═══════════════════════════════════════════════════════════════════════════════
 */
public record UserResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    String fullName,      // Computed field not in entity
    String role,          // Flattened from enum
    int pointsBalance,
    boolean isActive,
    LocalDateTime createdAt
) {
    /**
     * Factory method to create UserResponse from User entity.
     * 
     * This pattern keeps conversion logic in the DTO,
     * separating concerns from service layer.
     * 
     * @param user The entity to convert
     * @return DTO containing only safe-to-expose fields
     */
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getFullName(),       // Uses entity's computed method
            user.getRole().name(),    // Enum -> String for JSON
            user.getPointsBalance(),
            user.getIsActive(),
            user.getCreatedAt()
        );
    }
}
