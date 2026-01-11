package com.engagement.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Reward entity representing items in the rewards catalog.
 * 
 * Employees can redeem points for these items. Admins manage the catalog.
 * 
 * Key features:
 * - Point cost for redemption
 * - Inventory tracking (quantity)
 * - Category organization
 * - Active/inactive status for visibility control
 */
@Entity
@Table(name = "rewards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reward extends BaseEntity {
    
    @NotBlank(message = "Reward name is required")
    @Size(min = 1, max = 255, message = "Name must be between 1 and 255 characters")
    @Column(nullable = false, length = 255)
    private String name;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Min(value = 1, message = "Point cost must be at least 1")
    @Column(name = "point_cost", nullable = false)
    private Integer pointCost;
    
    @Min(value = 0, message = "Quantity cannot be negative")
    @Column(nullable = false)
    @Builder.Default
    private Integer quantity = 0;
    
    @Size(max = 500, message = "Image URL must not exceed 500 characters")
    @Column(name = "image_url", length = 500)
    private String imageUrl;
    
    @Size(max = 100, message = "Category must not exceed 100 characters")
    @Column(length = 100)
    private String category;
    
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    // ==========================================
    // Relationships
    // ==========================================
    
    @OneToMany(mappedBy = "reward")
    @Builder.Default
    private List<OrderItem> orderItems = new ArrayList<>();
    
    // ==========================================
    // Convenience Methods
    // ==========================================
    
    /**
     * Check if the reward is available for redemption.
     * 
     * @return true if active and has stock
     */
    public boolean isAvailable() {
        return isActive && quantity > 0;
    }
    
    /**
     * Check if there's enough stock for a given quantity.
     * 
     * @param requestedQuantity Quantity to check
     * @return true if sufficient stock exists
     */
    public boolean hasStock(int requestedQuantity) {
        return quantity >= requestedQuantity;
    }
    
    /**
     * Reduce inventory by given quantity.
     * 
     * @param quantityToDeduct Quantity to remove from inventory
     * @throws IllegalArgumentException if insufficient stock
     */
    public void deductStock(int quantityToDeduct) {
        if (!hasStock(quantityToDeduct)) {
            throw new IllegalArgumentException("Insufficient stock for reward: " + name);
        }
        this.quantity -= quantityToDeduct;
    }
    
    /**
     * Add stock to inventory.
     * 
     * @param quantityToAdd Quantity to add to inventory
     */
    public void addStock(int quantityToAdd) {
        if (quantityToAdd < 0) {
            throw new IllegalArgumentException("Cannot add negative stock");
        }
        this.quantity += quantityToAdd;
    }
}
