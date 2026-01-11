package com.engagement.repository;

import com.engagement.model.entity.Reward;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for Reward entity operations.
 * 
 * Provides queries for:
 * - Available rewards catalog
 * - Category filtering
 * - Inventory management
 */
@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {
    
    /**
     * Find all active rewards with stock (available for redemption).
     * 
     * @return List of available rewards
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0 ORDER BY r.category, r.pointCost")
    List<Reward> findAllAvailable();
    
    /**
     * Find all active rewards with stock (paginated).
     * 
     * @param pageable Pagination parameters
     * @return Page of available rewards
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0")
    Page<Reward> findAllAvailable(Pageable pageable);
    
    /**
     * Find rewards by category.
     * 
     * @param category Category name
     * @return List of rewards in the category
     */
    List<Reward> findByCategoryIgnoreCase(String category);
    
    /**
     * Find available rewards by category.
     * 
     * @param category Category name
     * @return List of available rewards in the category
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0 AND LOWER(r.category) = LOWER(:category) ORDER BY r.pointCost")
    List<Reward> findAvailableByCategory(@Param("category") String category);
    
    /**
     * Find rewards affordable with given points.
     * 
     * @param maxPoints Maximum point cost
     * @return List of affordable rewards
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0 AND r.pointCost <= :maxPoints ORDER BY r.pointCost DESC")
    List<Reward> findAffordableRewards(@Param("maxPoints") int maxPoints);
    
    /**
     * Find rewards with low stock (for inventory alerts).
     * 
     * @param threshold Stock threshold
     * @return List of rewards with stock at or below threshold
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity > 0 AND r.quantity <= :threshold ORDER BY r.quantity")
    List<Reward> findLowStockRewards(@Param("threshold") int threshold);
    
    /**
     * Find rewards that are out of stock.
     * 
     * @return List of out-of-stock rewards
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND r.quantity = 0")
    List<Reward> findOutOfStock();
    
    /**
     * Get all distinct categories.
     * 
     * @return List of category names
     */
    @Query("SELECT DISTINCT r.category FROM Reward r WHERE r.category IS NOT NULL ORDER BY r.category")
    List<String> findAllCategories();
    
    /**
     * Search rewards by name (partial match).
     * 
     * @param searchTerm Search term
     * @return List of matching rewards
     */
    @Query("SELECT r FROM Reward r WHERE r.isActive = true AND LOWER(r.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Reward> searchByName(@Param("searchTerm") String searchTerm);
    
    /**
     * Count rewards by category.
     * 
     * @return List of category counts
     */
    @Query("SELECT r.category, COUNT(r) FROM Reward r WHERE r.isActive = true GROUP BY r.category")
    List<Object[]> countByCategory();
}
