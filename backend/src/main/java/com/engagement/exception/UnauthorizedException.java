package com.engagement.exception;

/**
 * Thrown when authentication fails or credentials are invalid.
 * 
 * Returns HTTP 401 Unauthorized.
 * 
 * Usage:
 * <pre>
 * if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
 *     throw new UnauthorizedException("Invalid credentials");
 * }
 * </pre>
 */
public class UnauthorizedException extends EngagementException {
    
    public UnauthorizedException(String message) {
        super(message);
    }
    
    @Override
    public int getStatusCode() {
        return 401;
    }
}
