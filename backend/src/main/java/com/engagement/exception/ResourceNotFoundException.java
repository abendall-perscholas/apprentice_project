package com.engagement.exception;

/**
 * Thrown when a requested resource does not exist.
 * 
 * Returns HTTP 404 Not Found.
 * 
 * Usage:
 * <pre>
 * // By ID:
 * User user = userRepository.findById(id)
 *     .orElseThrow(() -> new ResourceNotFoundException("User", id));
 * 
 * // By other identifier:
 * User user = userRepository.findByEmail(email)
 *     .orElseThrow(() -> new ResourceNotFoundException("User", email));
 * </pre>
 */
public class ResourceNotFoundException extends EngagementException {
    
    private final String resourceType;
    private final Long resourceId;
    private final String identifier;
    
    /**
     * Constructor for lookup by numeric ID.
     */
    public ResourceNotFoundException(String resourceType, Long id) {
        super(String.format("%s not found with id: %d", resourceType, id));
        this.resourceType = resourceType;
        this.resourceId = id;
        this.identifier = String.valueOf(id);
    }
    
    /**
     * Constructor for lookup by string identifier (e.g., email, name).
     */
    public ResourceNotFoundException(String resourceType, String identifier) {
        super(String.format("%s not found: %s", resourceType, identifier));
        this.resourceType = resourceType;
        this.resourceId = null;
        this.identifier = identifier;
    }
    
    @Override
    public int getStatusCode() {
        return 404;
    }
    
    public String getResourceType() {
        return resourceType;
    }
    
    public Long getResourceId() {
        return resourceId;
    }
    
    public String getIdentifier() {
        return identifier;
    }
}
