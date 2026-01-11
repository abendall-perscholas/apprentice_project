package com.engagement.dto.response;

/**
 * Authentication response with JWT token.
 * 
 * Used by: POST /api/auth/login, POST /api/auth/register
 */
public record AuthResponse(
    String token,
    String tokenType,
    long expiresIn,
    UserResponse user
) {
    /**
     * Factory method with default Bearer token type.
     */
    public static AuthResponse of(String token, long expiresInSeconds, UserResponse user) {
        return new AuthResponse(
            token,
            "Bearer",
            expiresInSeconds,
            user
        );
    }
}
