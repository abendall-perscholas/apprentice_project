package com.engagement.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * OrderItem entity representing a line item within an order.
 * 
 * Each OrderItem references a Reward and records the quantity and
 * the point cost at the time of order (captured as points_each to
 * preserve historical pricing).
 */
@Entity
@Table(name = "order_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItem {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reward_id", nullable = false)
    private Reward reward;
    
    @Min(value = 1, message = "Quantity must be at least 1")
    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 1;
    
    @Min(value = 1, message = "Points each must be at least 1")
    @Column(name = "points_each", nullable = false)
    private Integer pointsEach;
    
    // ==========================================
    // Convenience Methods
    // ==========================================
    
    /**
     * Calculate total points for this line item.
     * 
     * @return quantity * pointsEach
     */
    public int getLineTotal() {
        return quantity * pointsEach;
    }
    
    /**
     * Create an order item from a reward with current pricing.
     * 
     * @param reward The reward being ordered
     * @param quantity Quantity to order
     * @return Configured OrderItem
     */
    public static OrderItem fromReward(Reward reward, int quantity) {
        return OrderItem.builder()
                .reward(reward)
                .quantity(quantity)
                .pointsEach(reward.getPointCost())
                .build();
    }
}
