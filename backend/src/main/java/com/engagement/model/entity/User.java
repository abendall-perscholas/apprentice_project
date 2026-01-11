package com.engagement.model.entity;

import com.engagement.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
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
 * User entity representing both employees and administrators.
 * 
 * Key features:
 * - Role-based access (ADMIN vs EMPLOYEE)
 * - Points balance tracking
 * - Soft delete via is_active flag
 * 
 * Security note: password_hash should never be exposed in API responses.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Column(nullable = false, unique = true, length = 255)
    private String email;
    
    @NotBlank(message = "Password is required")
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    
    @NotBlank(message = "First name is required")
    @Size(min = 1, max = 100, message = "First name must be between 1 and 100 characters")
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    
    @NotBlank(message = "Last name is required")
    @Size(min = 1, max = 100, message = "Last name must be between 1 and 100 characters")
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Role role = Role.EMPLOYEE;
    
    @Min(value = 0, message = "Points balance cannot be negative")
    @Column(name = "points_balance", nullable = false)
    @Builder.Default
    private Integer pointsBalance = 0;
    
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;
    
    // ==========================================
    // Relationships
    // ==========================================
    
    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<Order> orders = new ArrayList<>();
    
    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<PointsLedger> pointsTransactions = new ArrayList<>();
    
    // ==========================================
    // Convenience Methods
    // ==========================================
    
    /**
     * Get the user's full name.
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    /**
     * Check if user is an admin.
     */
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
    
    /**
     * Check if user can afford a redemption.
     * 
     * @param points Points required for redemption
     * @return true if user has sufficient balance
     */
    public boolean canAfford(int points) {
        return pointsBalance >= points;
    }
    
    /**
     * Deduct points from user's balance.
     * 
     * @param points Points to deduct
     * @throws IllegalArgumentException if insufficient balance
     */
    public void deductPoints(int points) {
        if (!canAfford(points)) {
            throw new IllegalArgumentException("Insufficient points balance");
        }
        this.pointsBalance -= points;
    }
    
    /**
     * Add points to user's balance.
     * 
     * @param points Points to add
     */
    public void addPoints(int points) {
        if (points < 0) {
            throw new IllegalArgumentException("Cannot add negative points");
        }
        this.pointsBalance += points;
    }
}
