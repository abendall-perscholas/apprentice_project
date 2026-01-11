package com.engagement.repository;

import com.engagement.model.entity.PointsLedger;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for PointsLedger entity operations.
 * 
 * Provides queries for:
 * - User transaction history
 * - Points auditing
 * - Analytics
 */
@Repository
public interface PointsLedgerRepository extends JpaRepository<PointsLedger, Long> {
    
    /**
     * Find all transactions for a user.
     * 
     * @param userId User ID
     * @return List of transactions ordered by date (newest first)
     */
    List<PointsLedger> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * Find all transactions for a user (paginated).
     * 
     * @param userId User ID
     * @param pageable Pagination parameters
     * @return Page of transactions
     */
    Page<PointsLedger> findByUserId(Long userId, Pageable pageable);
    
    /**
     * Find transactions by reference type (e.g., "ORDER", "AWARD").
     * 
     * @param referenceType Reference type
     * @return List of matching transactions
     */
    List<PointsLedger> findByReferenceTypeOrderByCreatedAtDesc(String referenceType);
    
    /**
     * Find transactions for a specific reference (e.g., a specific order).
     * 
     * @param referenceType Reference type
     * @param referenceId Reference ID
     * @return List of transactions for the reference
     */
    List<PointsLedger> findByReferenceTypeAndReferenceId(String referenceType, Long referenceId);
    
    /**
     * Calculate total points from ledger for a user.
     * Should match the user's points_balance for data integrity.
     * 
     * @param userId User ID
     * @return Sum of all points changes
     */
    @Query("SELECT COALESCE(SUM(pl.pointsChange), 0) FROM PointsLedger pl WHERE pl.user.id = :userId")
    Long calculateTotalPointsForUser(@Param("userId") Long userId);
    
    /**
     * Find transactions in a date range.
     * 
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return List of transactions in the range
     */
    @Query("SELECT pl FROM PointsLedger pl WHERE pl.createdAt BETWEEN :startDate AND :endDate ORDER BY pl.createdAt DESC")
    List<PointsLedger> findTransactionsInDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Find points awarded by a specific admin.
     * 
     * @param adminUserId Admin user ID
     * @return List of transactions by the admin
     */
    List<PointsLedger> findByAdminUserIdOrderByCreatedAtDesc(Long adminUserId);
    
    /**
     * Get total points awarded in a period.
     * 
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return Total points awarded (positive changes only)
     */
    @Query("SELECT COALESCE(SUM(pl.pointsChange), 0) FROM PointsLedger pl WHERE pl.pointsChange > 0 AND pl.createdAt BETWEEN :startDate AND :endDate")
    Long getTotalPointsAwardedInPeriod(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Find users with discrepancies between balance and ledger sum.
     * Used for data integrity auditing.
     * 
     * @return List of user IDs with discrepancies
     */
    @Query("SELECT u.id, u.pointsBalance, COALESCE(SUM(pl.pointsChange), 0) " +
           "FROM User u LEFT JOIN PointsLedger pl ON u.id = pl.user.id " +
           "WHERE u.role = 'EMPLOYEE' " +
           "GROUP BY u.id, u.pointsBalance " +
           "HAVING u.pointsBalance != COALESCE(SUM(pl.pointsChange), 0)")
    List<Object[]> findPointsBalanceDiscrepancies();
    
    /**
     * Get recent transactions for dashboard.
     * 
     * @param limit Number of transactions to return
     * @return List of recent transactions
     */
    @Query("SELECT pl FROM PointsLedger pl ORDER BY pl.createdAt DESC")
    List<PointsLedger> findRecentTransactions(Pageable limit);
}
