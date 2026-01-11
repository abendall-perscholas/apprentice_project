package com.engagement.model.entity;

import com.engagement.model.enums.OrderStatus;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Order entity representing a points redemption by an employee.
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 * INSTRUCTOR NOTES - See Module 305: JDBC & Hibernate
 * ═══════════════════════════════════════════════════════════════════════════════
 * 
 * This entity demonstrates several important JPA relationship patterns:
 * 
 * 1. FetchType.LAZY vs EAGER (Lesson 305.5 - Entity Relationships)
 *    - LAZY: Data loaded only when accessed (N+1 query risk, but efficient)
 *    - EAGER: Data loaded immediately with parent (can cause performance issues)
 *    - Best Practice: Default to LAZY, use fetch joins when needed
 * 
 * 2. CascadeType.ALL (Lesson 305.5)
 *    - ALL = PERSIST + MERGE + REMOVE + REFRESH + DETACH
 *    - Saving Order automatically saves its OrderItems
 *    - Deleting Order automatically deletes its OrderItems
 *    - Use with care! Only for true parent-child ownership
 * 
 * 3. orphanRemoval = true (Lesson 305.5)
 *    - If OrderItem is removed from the list, it's deleted from DB
 *    - Maintains referential integrity automatically
 * 
 * 4. @Builder.Default (Lombok)
 *    - Provides default value when using builder pattern
 *    - Without this, builder would set field to null
 * 
 * Teaching Points:
 * - @ManyToOne is EAGER by default - we explicitly set LAZY for performance
 * - @OneToMany is LAZY by default - good, but watch for N+1 queries
 * - Use @EntityGraph in repository for optimized fetching
 * 
 * ═══════════════════════════════════════════════════════════════════════════════
 */
@Entity
@Table(name = "orders")  // "order" is a SQL reserved word, so we use "orders"
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order extends BaseEntity {
    
    /**
     * The user who placed this order.
     * 
     * FetchType.LAZY: User data is loaded only when order.getUser() is called.
     * This prevents loading all user data when we only need order information.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Min(value = 0, message = "Total points cannot be negative")
    @Column(name = "total_points", nullable = false)
    @Builder.Default
    private Integer totalPoints = 0;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private OrderStatus status = OrderStatus.PENDING;
    
    @Column(name = "shipping_address", columnDefinition = "TEXT")
    private String shippingAddress;
    
    @Column(columnDefinition = "TEXT")
    private String notes;
    
    // ==========================================
    // Relationships
    // ==========================================
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<OrderItem> items = new ArrayList<>();
    
    // ==========================================
    // Convenience Methods
    // ==========================================
    
    /**
     * Add an item to the order.
     * Automatically updates the total points.
     * 
     * @param item OrderItem to add
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        recalculateTotal();
    }
    
    /**
     * Remove an item from the order.
     * Automatically updates the total points.
     * 
     * @param item OrderItem to remove
     */
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        recalculateTotal();
    }
    
    /**
     * Recalculate total points from all items.
     */
    public void recalculateTotal() {
        this.totalPoints = items.stream()
                .mapToInt(item -> item.getPointsEach() * item.getQuantity())
                .sum();
    }
    
    /**
     * Transition to a new status if valid.
     * 
     * @param newStatus Target status
     * @throws IllegalStateException if transition is not allowed
     */
    public void transitionTo(OrderStatus newStatus) {
        if (!status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("Cannot transition from %s to %s", status, newStatus)
            );
        }
        this.status = newStatus;
    }
    
    /**
     * Check if order can be cancelled.
     * 
     * @return true if order is in a cancellable state
     */
    public boolean canBeCancelled() {
        return status.canTransitionTo(OrderStatus.CANCELLED);
    }
    
    /**
     * Check if order is in a terminal state.
     * 
     * @return true if no further status changes are allowed
     */
    public boolean isComplete() {
        return status.isTerminal();
    }
}
