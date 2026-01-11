package com.engagement.model.entity;

import com.engagement.model.enums.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;

import java.time.LocalDateTime;

/**
 * PointsLedger entity for tracking all points transactions.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 305.5: Entity Relationships
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This entity demonstrates the IMMUTABLE AUDIT TRAIL pattern.
 * 
 * Pattern Overview:
 * - Records are INSERT-ONLY (never updated or deleted)
 * - Each record captures a point-in-time snapshot
 * - SUM of all pointsChange = user's current balance
 * - Provides complete audit history for compliance
 * 
 * Why Immutable?
 * 1. Compliance: Financial/points transactions need audit trail
 * 2. Debugging: Can trace exactly what happened and when
 * 3. Reconciliation: Can recalculate balances from ledger
 * 4. Security: Tamper-evident (changes would break SUM)
 * 
 * Design Notes:
 * - balanceAfter: Snapshot of balance after this transaction
 * - referenceType + referenceId: Links to related records
 * - No @LastModifiedDate (records never modified)
 * - Static factory methods ensure consistent creation
 * 
 * Database Pattern:
 * - This is similar to a bank ledger or accounting journal
 * - Each entry is a debit (+) or credit (-) to the account
 * - Current balance = SUM(points_change) WHERE user_id = X
 * 
 * @see TransactionType for transaction categories
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Entity
@Table(name = "points_ledger")
@Getter
@Setter  // Note: In practice, setters should be package-private or removed for immutability
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointsLedger {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    /**
     * Points change amount.
     * Positive value = points added (award, refund)
     * Negative value = points deducted (redemption)
     */
    @Column(name = "points_change", nullable = false)
    private Integer pointsChange;
    
    /**
     * User's balance after this transaction.
     */
    @Column(name = "balance_after", nullable = false)
    private Integer balanceAfter;
    
    /**
     * Type of transaction (AWARD, REDEMPTION, REFUND, ADJUSTMENT).
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType transactionType;
    
    @NotBlank(message = "Reason is required")
    @Column(nullable = false, length = 255)
    private String reason;
    
    /**
     * Type of related record (e.g., "ORDER", "AWARD", "ADJUSTMENT")
     */
    @Column(name = "reference_type", length = 50)
    private String referenceType;
    
    /**
     * ID of the related record
     */
    @Column(name = "reference_id")
    private Long referenceId;
    
    /**
     * Admin who performed this action (null for system actions like order redemption)
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_user_id")
    private User adminUser;
    
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // ==========================================
    // Static Factory Methods
    // ==========================================
    
    /**
     * Create a ledger entry for points awarded by an admin.
     * 
     * @param employee The employee receiving points
     * @param points The number of points awarded
     * @param reason The reason for the award
     * @param admin The admin performing the action
     * @param balanceAfter The employee's balance after this transaction
     * @return A new PointsLedger entry
     */
    public static PointsLedger forAward(User employee, int points, String reason, User admin, int balanceAfter) {
        return PointsLedger.builder()
                .user(employee)
                .pointsChange(points)
                .balanceAfter(balanceAfter)
                .transactionType(TransactionType.AWARD)
                .reason(reason)
                .referenceType("AWARD")
                .adminUser(admin)
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    /**
     * Create a ledger entry for order redemption.
     * 
     * @param employee The employee spending points
     * @param points The number of points spent (will be stored as negative)
     * @param orderId The order reference
     * @param balanceAfter The employee's balance after this transaction
     * @return A new PointsLedger entry
     */
    public static PointsLedger forRedemption(User employee, int points, Long orderId, int balanceAfter) {
        return PointsLedger.builder()
                .user(employee)
                .pointsChange(-points) // Negative because points are spent
                .balanceAfter(balanceAfter)
                .transactionType(TransactionType.REDEMPTION)
                .reason("Order redemption")
                .referenceType("ORDER")
                .referenceId(orderId)
                .createdAt(LocalDateTime.now())
                .build();
    }
    
    /**
     * Create a ledger entry for order cancellation refund.
     * 
     * @param employee The employee receiving the refund
     * @param points The number of points refunded
     * @param orderId The cancelled order reference
     * @param admin The admin performing the cancellation
     * @param balanceAfter The employee's balance after this transaction
     * @return A new PointsLedger entry
     */
    public static PointsLedger forRefund(User employee, int points, Long orderId, User admin, int balanceAfter) {
        return PointsLedger.builder()
                .user(employee)
                .pointsChange(points) // Positive because points are returned
                .balanceAfter(balanceAfter)
                .transactionType(TransactionType.REFUND)
                .reason("Order cancellation refund")
                .referenceType("ORDER")
                .referenceId(orderId)
                .adminUser(admin)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
