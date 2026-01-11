package com.engagement.repository;

import com.engagement.model.entity.Order;
import com.engagement.model.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for Order entity operations.
 * 
 * Provides queries for:
 * - User order history
 * - Order status filtering
 * - Analytics and reporting
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    
    /**
     * Find all orders for a specific user.
     * 
     * @param userId User ID
     * @return List of orders for the user
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    /**
     * Find all orders for a specific user (paginated).
     * 
     * @param userId User ID
     * @param pageable Pagination parameters
     * @return Page of orders for the user
     */
    Page<Order> findByUserId(Long userId, Pageable pageable);
    
    /**
     * Find orders by status.
     * 
     * @param status Order status
     * @return List of orders with the status
     */
    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);
    
    /**
     * Find orders by status (paginated).
     * 
     * @param status Order status
     * @param pageable Pagination parameters
     * @return Page of orders with the status
     */
    Page<Order> findByStatus(OrderStatus status, Pageable pageable);
    
    /**
     * Find orders for a user with a specific status.
     * 
     * @param userId User ID
     * @param status Order status
     * @return List of matching orders
     */
    List<Order> findByUserIdAndStatus(Long userId, OrderStatus status);
    
    /**
     * Find orders created within a date range.
     * 
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return List of orders in the range
     */
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate ORDER BY o.createdAt DESC")
    List<Order> findOrdersInDateRange(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Get total points redeemed by a user.
     * 
     * @param userId User ID
     * @return Total points from completed orders
     */
    @Query("SELECT COALESCE(SUM(o.totalPoints), 0) FROM Order o WHERE o.user.id = :userId AND o.status != 'CANCELLED'")
    Long getTotalPointsRedeemedByUser(@Param("userId") Long userId);
    
    /**
     * Count orders by status.
     * 
     * @param status Order status
     * @return Count of orders
     */
    Long countByStatus(OrderStatus status);
    
    /**
     * Get order count by status for dashboard.
     * 
     * @return List of status counts
     */
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> countOrdersByStatus();
    
    /**
     * Find recent orders (for admin dashboard).
     * 
     * @param limit Number of orders to return
     * @return List of recent orders
     */
    @Query("SELECT o FROM Order o ORDER BY o.createdAt DESC")
    List<Order> findRecentOrders(Pageable limit);
    
    /**
     * Find orders with their items eagerly loaded.
     * Avoids N+1 query problem.
     * 
     * @param orderId Order ID
     * @return Order with items loaded
     */
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :orderId")
    Order findByIdWithItems(@Param("orderId") Long orderId);
    
    /**
     * Get total points redeemed in a date range.
     * 
     * @param startDate Start of date range
     * @param endDate End of date range
     * @return Total points redeemed
     */
    @Query("SELECT COALESCE(SUM(o.totalPoints), 0) FROM Order o WHERE o.status = 'DELIVERED' AND o.createdAt BETWEEN :startDate AND :endDate")
    Long getTotalPointsRedeemedInPeriod(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
}
