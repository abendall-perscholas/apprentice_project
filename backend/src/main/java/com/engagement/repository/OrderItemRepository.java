package com.engagement.repository;

import com.engagement.model.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for OrderItem entity operations.
 * 
 * Note: Most OrderItem operations are done through the Order entity
 * with cascade operations. This repository provides specialized queries.
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    
    /**
     * Find all items for a specific order.
     * 
     * @param orderId Order ID
     * @return List of items in the order
     */
    List<OrderItem> findByOrderId(Long orderId);
    
    /**
     * Find all order items for a specific reward.
     * Useful for determining reward popularity.
     * 
     * @param rewardId Reward ID
     * @return List of order items containing the reward
     */
    List<OrderItem> findByRewardId(Long rewardId);
    
    /**
     * Count how many times a reward has been ordered.
     * 
     * @param rewardId Reward ID
     * @return Number of times ordered
     */
    @Query("SELECT COUNT(oi) FROM OrderItem oi WHERE oi.reward.id = :rewardId")
    Long countByRewardId(@Param("rewardId") Long rewardId);
    
    /**
     * Get total units ordered for a reward.
     * 
     * @param rewardId Reward ID
     * @return Total quantity ordered
     */
    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi WHERE oi.reward.id = :rewardId")
    Long getTotalQuantityOrderedByReward(@Param("rewardId") Long rewardId);
    
    /**
     * Get most popular rewards by order count.
     * 
     * @return List of [rewardId, count] pairs
     */
    @Query("SELECT oi.reward.id, COUNT(oi) as orderCount FROM OrderItem oi GROUP BY oi.reward.id ORDER BY orderCount DESC")
    List<Object[]> findMostPopularRewards();
    
    /**
     * Get reward popularity with reward details.
     * 
     * @return List of [reward, count, totalQuantity] data
     */
    @Query("SELECT oi.reward, COUNT(oi), SUM(oi.quantity) FROM OrderItem oi " +
           "JOIN oi.order o WHERE o.status != 'CANCELLED' " +
           "GROUP BY oi.reward ORDER BY COUNT(oi) DESC")
    List<Object[]> getRewardPopularityReport();
}
