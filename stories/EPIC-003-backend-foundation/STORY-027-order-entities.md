# STORY-027: Create Order and OrderItem Entities

**Module:** JDBC and Hibernate (305)  
**Date Range:** 3/13 - 3/18  
**Story Points:** 5

---

## What You're Building

The Order and OrderItem JPA entities with proper relationships. This introduces JPA relationship mappings (@OneToMany, @ManyToOne) and cascade operations.

---

## Deliverables

| File | Purpose |
|------|---------|
| `entity/Order.java` | JPA entity for orders |
| `entity/OrderItem.java` | JPA entity for order line items |
| `entity/OrderStatus.java` | Enum for order status values |
| `repository/OrderRepository.java` | Order data access |
| `repository/OrderItemRepository.java` | OrderItem data access |

---

## Entity Relationships

```
┌──────────────────┐         ┌──────────────────┐         ┌──────────────────┐
│       User       │         │      Order       │         │    OrderItem     │
├──────────────────┤         ├──────────────────┤         ├──────────────────┤
│ id               │◄───────┐│ id               │◄───────┐│ id               │
│ ...              │  1   N ││ user_id (FK)     │  1   N ││ order_id (FK)    │
└──────────────────┘        ││ total_points     │        ││ reward_id (FK)   │
                            ││ status           │        ││ quantity         │
                            │└──────────────────┘        ││ points_each      │
                            │                            │└──────────────────┘
                            │                            │         │
                            │                            │         │ N
                            │                            │         │
                            │                            │         ▼ 1
                            │                            │ ┌──────────────────┐
                            └────────────────────────────┘ │      Reward      │
                                                           ├──────────────────┤
                                                           │ id               │
                                                           │ ...              │
                                                           └──────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I create an Order with OrderItems
When I save the order
Then the items should be cascade-saved automatically

Given an order exists
When I query with JOIN FETCH on items
Then I should get the order with all items loaded

Given I delete an order
When the cascade is configured correctly
Then all order items should be deleted automatically

Given orders exist for a user
When I call findByUserId(userId)
Then I should get all orders for that user
```

---

## Your Task

### Step 1: Create OrderStatus Enum

**File:** `entity/OrderStatus.java`

```java
package com.company.engagement.entity;

/**
 * Possible states for an order.
 * 
 * Flow: PENDING → APPROVED → SHIPPED → DELIVERED
 *       PENDING → CANCELLED (can cancel before approval)
 */
public enum OrderStatus {
    PENDING,    // Just placed, awaiting admin approval
    APPROVED,   // Admin approved, preparing to ship
    SHIPPED,    // In transit
    DELIVERED,  // Complete
    CANCELLED   // Cancelled (points refunded)
}
```

### Step 2: Create Order Entity

**File:** `entity/Order.java`

```java
package com.company.engagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")  // "order" is a reserved SQL keyword!
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO: Define ManyToOne relationship to User
    // - The foreign key column is "user_id"
    // - Should not allow null (every order needs a user)
    // - FetchType.LAZY for performance
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    // TODO: Map total_points
    @Column(name = "total_points", nullable = false)
    @NotNull
    @Min(value = 0)
    private Integer totalPoints;

    // TODO: Map status enum
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status = OrderStatus.PENDING;

    // TODO: Map optional shipping_address
    @Column(name = "shipping_address", columnDefinition = "TEXT")
    private String shippingAddress;

    // TODO: Map optional notes
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // TODO: Define OneToMany relationship to OrderItems
    // - mappedBy = "order" (the field name in OrderItem)
    // - CascadeType.ALL so saving order saves items
    // - orphanRemoval = true so removing from list deletes item
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    // Timestamps
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Constructors
    public Order() {}

    public Order(User user) {
        this.user = user;
        this.status = OrderStatus.PENDING;
        this.totalPoints = 0;
    }

    // Helper method: add item to order
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
        recalculateTotal();
    }

    // Helper method: remove item from order
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
        recalculateTotal();
    }

    // Helper method: recalculate total from items
    public void recalculateTotal() {
        this.totalPoints = items.stream()
            .mapToInt(item -> item.getPointsEach() * item.getQuantity())
            .sum();
    }

    // TODO: Generate getters and setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Integer getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(Integer totalPoints) {
        this.totalPoints = totalPoints;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
```

### Step 3: Create OrderItem Entity

**File:** `entity/OrderItem.java`

```java
package com.company.engagement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // TODO: Define ManyToOne relationship to Order
    // - FetchType.LAZY for performance
    // - JoinColumn specifies the FK column name
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @NotNull
    private Order order;

    // TODO: Define ManyToOne relationship to Reward
    // - We keep this as LAZY and fetch when needed
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reward_id", nullable = false)
    @NotNull
    private Reward reward;

    // TODO: Map quantity with minimum 1
    @Column(name = "quantity", nullable = false)
    @NotNull
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity = 1;

    // TODO: Map points_each (snapshot of price at order time)
    @Column(name = "points_each", nullable = false)
    @NotNull
    @Min(value = 1)
    private Integer pointsEach;

    // Constructors
    public OrderItem() {}

    public OrderItem(Order order, Reward reward, Integer quantity) {
        this.order = order;
        this.reward = reward;
        this.quantity = quantity;
        this.pointsEach = reward.getPointCost(); // Snapshot the current price!
    }

    // Helper: calculate line total
    public Integer getLineTotal() {
        return quantity * pointsEach;
    }

    // TODO: Generate getters and setters
    
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Reward getReward() {
        return reward;
    }

    public void setReward(Reward reward) {
        this.reward = reward;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getPointsEach() {
        return pointsEach;
    }

    public void setPointsEach(Integer pointsEach) {
        this.pointsEach = pointsEach;
    }
}
```

### Step 4: Create Repositories

**File:** `repository/OrderRepository.java`

```java
package com.company.engagement.repository;

import com.company.engagement.entity.Order;
import com.company.engagement.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Find orders for a specific user, newest first.
     */
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * Find orders by status.
     */
    List<Order> findByStatus(OrderStatus status);

    /**
     * Find order with items eagerly loaded (avoids N+1 problem).
     */
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items WHERE o.id = :id")
    Optional<Order> findByIdWithItems(@Param("id") Long id);

    /**
     * Find all orders for a user with items eagerly loaded.
     */
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN FETCH o.items WHERE o.user.id = :userId ORDER BY o.createdAt DESC")
    List<Order> findByUserIdWithItems(@Param("userId") Long userId);

    /**
     * Count orders by status (for admin dashboard).
     */
    long countByStatus(OrderStatus status);
}
```

**File:** `repository/OrderItemRepository.java`

```java
package com.company.engagement.repository;

import com.company.engagement.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Find all items for an order.
     */
    List<OrderItem> findByOrderId(Long orderId);

    /**
     * Find all order items containing a specific reward.
     * Useful for checking if a reward has been ordered.
     */
    List<OrderItem> findByRewardId(Long rewardId);
}
```

---

## Understanding Relationships

### Why ManyToOne vs OneToMany?

```
Order ←───────────── OrderItem
       OneToMany      ManyToOne
       (owner: Order) (owner: OrderItem)

- OrderItem is the "owning side" (has the FK column)
- Order is the "inverse side" (uses mappedBy)
```

### Why CascadeType.ALL and orphanRemoval?

```java
@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
private List<OrderItem> items;
```

- **CascadeType.ALL:** When you save/delete Order, it saves/deletes items
- **orphanRemoval:** When you `items.remove(item)`, it deletes from DB

---

## Verification

- [ ] Order and OrderItem entities compile
- [ ] OrderStatus enum has all 5 values
- [ ] Repositories extend JpaRepository
- [ ] Application starts without mapping errors
- [ ] H2 console shows orders and order_items tables

---

## Test Your Work

```java
@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RewardRepository rewardRepository;

    @Test
    void shouldCascadeSaveItems() {
        // Given
        User user = userRepository.save(new User("test@test.com", "hash", "Test", "User"));
        Reward reward = rewardRepository.save(new Reward("Test Reward", null, 500, 10, "Test"));

        Order order = new Order(user);
        order.setShippingAddress("123 Main St");
        
        OrderItem item = new OrderItem(order, reward, 2);
        order.addItem(item);

        // When - save only the order
        Order saved = orderRepository.save(order);

        // Then - items should be saved via cascade
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getItems()).hasSize(1);
        assertThat(saved.getItems().get(0).getId()).isNotNull();
        assertThat(saved.getTotalPoints()).isEqualTo(1000); // 500 * 2
    }
}
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] JPA @ManyToOne and @OneToMany relationships
- [ ] Owning side vs inverse side of relationships
- [ ] CascadeType options (ALL, PERSIST, MERGE, REMOVE)
- [ ] orphanRemoval for automatic deletion
- [ ] FetchType.LAZY vs EAGER and the N+1 problem
- [ ] JOIN FETCH for eager loading in queries
- [ ] Bidirectional relationship management (addItem/removeItem helpers)
