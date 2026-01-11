package com.engagement.service;

import com.engagement.dto.response.PointsLedgerResponse;
import com.engagement.exception.InsufficientPointsException;
import com.engagement.exception.ResourceNotFoundException;
import com.engagement.model.entity.PointsLedger;
import com.engagement.model.entity.User;
import com.engagement.repository.PointsLedgerRepository;
import com.engagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer for Points operations.
 * 
 * Responsibilities:
 * - Award points to employees (admin action)
 * - Deduct points for orders
 * - Refund points for cancelled orders
 * - Maintain audit trail in points_ledger
 * 
 * @see PointsLedger
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PointsService {
    
    private final UserRepository userRepository;
    private final PointsLedgerRepository ledgerRepository;
    
    /**
     * Award points to an employee.
     * 
     * Business rules:
     * - Points must be positive
     * - User must exist and be active
     * - Creates audit entry in ledger
     * 
     * @param userId Employee to award points to
     * @param points Number of points (must be positive)
     * @param reason Explanation for the award
     * @param adminId Admin performing the action
     * @return Updated user with new balance
     */
    @Transactional
    public User awardPoints(Long userId, int points, String reason, Long adminId) {
        log.info("Awarding {} points to user {} by admin {}", points, userId, adminId);
        
        if (points <= 0) {
            throw new IllegalArgumentException("Points must be positive");
        }
        
        User user = findUserOrThrow(userId);
        User admin = findUserOrThrow(adminId);
        
        // Update balance
        int newBalance = user.getPointsBalance() + points;
        user.setPointsBalance(newBalance);
        
        // Create audit entry (balance after is passed to factory method)
        PointsLedger ledger = PointsLedger.forAward(user, points, reason, admin, newBalance);
        ledgerRepository.save(ledger);
        
        log.info("Awarded {} points to user {}. New balance: {}", points, userId, newBalance);
        return user;
    }
    
    /**
     * Deduct points for an order.
     * 
     * Business rules:
     * - User must have sufficient balance
     * - Creates audit entry with order reference
     * 
     * @param userId User placing the order
     * @param points Points to deduct
     * @param orderId Reference to the order
     * @throws InsufficientPointsException if balance too low
     */
    @Transactional
    public void deductPointsForOrder(Long userId, int points, Long orderId) {
        log.info("Deducting {} points from user {} for order {}", points, userId, orderId);
        
        User user = findUserOrThrow(userId);
        
        // Validate sufficient balance
        if (user.getPointsBalance() < points) {
            throw new InsufficientPointsException(user.getPointsBalance(), points);
        }
        
        // Update balance
        int newBalance = user.getPointsBalance() - points;
        user.setPointsBalance(newBalance);
        
        // Create audit entry (negative points change, balance after passed to factory)
        PointsLedger ledger = PointsLedger.forRedemption(user, points, orderId, newBalance);
        ledgerRepository.save(ledger);
        
        log.info("Deducted {} points from user {}. New balance: {}", points, userId, newBalance);
    }
    
    /**
     * Refund points for a cancelled order.
     * 
     * @param userId User to refund
     * @param points Points to restore
     * @param orderId Reference to the cancelled order
     * @param adminId Admin performing the cancellation
     */
    @Transactional
    public void refundPoints(Long userId, int points, Long orderId, Long adminId) {
        log.info("Refunding {} points to user {} for order {} by admin {}", 
                points, userId, orderId, adminId);
        
        User user = findUserOrThrow(userId);
        User admin = findUserOrThrow(adminId);
        
        // Update balance
        int newBalance = user.getPointsBalance() + points;
        user.setPointsBalance(newBalance);
        
        // Create audit entry (balance after passed to factory)
        PointsLedger ledger = PointsLedger.forRefund(user, points, orderId, admin, newBalance);
        ledgerRepository.save(ledger);
        
        log.info("Refunded {} points to user {}. New balance: {}", points, userId, newBalance);
    }
    
    /**
     * Get points history for a user.
     */
    @Transactional(readOnly = true)
    public List<PointsLedgerResponse> getPointsHistory(Long userId) {
        log.debug("Fetching points history for user {}", userId);
        
        // Verify user exists
        findUserOrThrow(userId);
        
        return ledgerRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(PointsLedgerResponse::from)
                .toList();
    }
    
    /**
     * Get total points awarded across all employees.
     */
    @Transactional(readOnly = true)
    public Long getTotalPointsAwarded() {
        Long total = userRepository.getTotalEmployeePoints();
        return total != null ? total : 0L;
    }
    
    // ========== Helper Methods ==========
    
    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
