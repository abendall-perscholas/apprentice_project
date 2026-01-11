package com.engagement.exception;

/**
 * Thrown when attempting to register a user with an email that already exists.
 * 
 * Returns HTTP 409 Conflict.
 * 
 * Usage:
 * <pre>
 * if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
 *     throw new DuplicateEmailException(email);
 * }
 * </pre>
 */
public class DuplicateEmailException extends EngagementException {
    
    private final String email;
    
    public DuplicateEmailException(String email) {
        super("Email already registered: " + email);
        this.email = email;
    }
    
    @Override
    public int getStatusCode() {
        return 409; // Conflict
    }
    
    public String getEmail() {
        return email;
    }
}
