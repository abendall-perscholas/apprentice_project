package com.engagement.security;

import com.engagement.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Security service for order-level authorization checks.
 * 
 * Used in @PreAuthorize expressions like:
 * @PreAuthorize("hasRole('ADMIN') or @orderSecurityService.isOrderOwner(#id, #userId)")
 * 
 * This allows checking if the current user owns a specific order.
 */
@Service("orderSecurityService")
@RequiredArgsConstructor
public class OrderSecurityService {
    
    private final OrderRepository orderRepository;
    
    /**
     * Check if the user owns the specified order.
     * 
     * Security Note: Returns false (not throws) when order doesn't exist.
     * This prevents information leakage about which order IDs exist.
     * The controller will return 404 after authorization fails.
     * 
     * @param orderId Order to check
     * @param userId User making the request
     * @return true if user owns the order, false otherwise
     */
    public boolean isOrderOwner(Long orderId, Long userId) {
        return orderRepository.findById(orderId)
                .map(order -> order.getUser().getId().equals(userId))
                .orElse(false);  // Intentionally false, not exception - see Javadoc
    }
}
