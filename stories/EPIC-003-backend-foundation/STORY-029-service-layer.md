# STORY-029: Create Service Layer with Business Logic

**Module:** Java EE / Spring Boot (307)  
**Date Range:** 3/23 - 4/3  
**Story Points:** 8

---

## What You're Building

The service layer that contains all business logic. Services coordinate between controllers and repositories, handle transactions, and enforce business rules.

---

## Deliverables

| File | Purpose |
|------|---------|
| `service/UserService.java` | User management and authentication |
| `service/RewardService.java` | Reward catalog operations |
| `service/OrderService.java` | Order processing and point deductions |
| `service/PointsService.java` | Points transactions and balance updates |

---

## Service Layer Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                           Controller                                │
│                     (HTTP request handling)                         │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────────┐
│                            Service                                  │
│                     (Business logic, transactions)                  │
│  • Validates business rules                                         │
│  • Coordinates multiple repositories                                │
│  • Handles transactions (@Transactional)                           │
└───────────────────────────────┬─────────────────────────────────────┘
                                │
                                ▼
┌─────────────────────────────────────────────────────────────────────┐
│                           Repository                                │
│                     (Data access only)                              │
└─────────────────────────────────────────────────────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given a user tries to place an order
When their points balance is insufficient
Then an InsufficientPointsException should be thrown
And the order should not be created

Given an order is placed successfully
When the transaction completes
Then the user's points should be deducted
And a points ledger entry should be created
And reward quantities should be decremented

Given an admin cancels an order
When the cancellation completes
Then the user's points should be refunded
And a refund ledger entry should be created
And reward quantities should be restored
```

---

## Your Task

### Step 1: Create UserService

**File:** `service/UserService.java`

```java
package com.company.engagement.service;

import com.company.engagement.entity.PointsLedger;
import com.company.engagement.entity.Role;
import com.company.engagement.entity.User;
import com.company.engagement.exception.DuplicateEmailException;
import com.company.engagement.exception.ResourceNotFoundException;
import com.company.engagement.repository.PointsLedgerRepository;
import com.company.engagement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)  // Default to read-only, override for writes
public class UserService {

    private final UserRepository userRepository;
    private final PointsLedgerRepository ledgerRepository;
    private final PasswordEncoder passwordEncoder;

    // TODO: Constructor injection (Spring will autowire)
    public UserService(UserRepository userRepository, 
                       PointsLedgerRepository ledgerRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.ledgerRepository = ledgerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Register a new user with signup bonus.
     */
    @Transactional  // Write transaction
    public User registerUser(String email, String password, String firstName, String lastName) {
        // TODO: Check if email already exists
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("Email already registered: " + email);
        }

        // TODO: Create user with hashed password
        User user = new User(
            email,
            passwordEncoder.encode(password),
            firstName,
            lastName
        );
        user.setPointsBalance(1000);  // Signup bonus
        User savedUser = userRepository.save(user);

        // TODO: Create ledger entry for signup bonus
        ledgerRepository.save(PointsLedger.signupBonus(savedUser, 1000));

        return savedUser;
    }

    /**
     * Find user by email for authentication.
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    /**
     * Get user by ID.
     */
    public User findById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    /**
     * Get all users (admin only).
     */
    public List<User> findAll() {
        return userRepository.findAll();
    }

    /**
     * Get all employees (admin only).
     */
    public List<User> findAllEmployees() {
        return userRepository.findByRole(Role.EMPLOYEE);
    }

    /**
     * Update user's active status.
     */
    @Transactional
    public User setActive(Long userId, boolean active) {
        User user = findById(userId);
        user.setIsActive(active);
        return userRepository.save(user);
    }
}
```

### Step 2: Create RewardService

**File:** `service/RewardService.java`

```java
package com.company.engagement.service;

import com.company.engagement.entity.Reward;
import com.company.engagement.exception.ResourceNotFoundException;
import com.company.engagement.repository.RewardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class RewardService {

    private final RewardRepository rewardRepository;

    public RewardService(RewardRepository rewardRepository) {
        this.rewardRepository = rewardRepository;
    }

    /**
     * Get all available rewards (for catalog display).
     */
    public List<Reward> findAvailableRewards() {
        return rewardRepository.findAvailableRewards();
    }

    /**
     * Get rewards by category.
     */
    public List<Reward> findByCategory(String category) {
        return rewardRepository.findAvailableByCategory(category);
    }

    /**
     * Get all categories.
     */
    public List<String> findAllCategories() {
        return rewardRepository.findDistinctCategories();
    }

    /**
     * Get reward by ID.
     */
    public Reward findById(Long id) {
        return rewardRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reward not found with id: " + id));
    }

    /**
     * Find rewards user can afford.
     */
    public List<Reward> findAffordable(int maxPoints) {
        return rewardRepository.findAffordableRewards(maxPoints);
    }

    /**
     * Search rewards by name.
     */
    public List<Reward> search(String query) {
        return rewardRepository.searchByName(query);
    }

    // Admin operations

    /**
     * Get all rewards (including inactive).
     */
    public List<Reward> findAll() {
        return rewardRepository.findAll();
    }

    /**
     * Create a new reward.
     */
    @Transactional
    public Reward create(Reward reward) {
        return rewardRepository.save(reward);
    }

    /**
     * Update an existing reward.
     */
    @Transactional
    public Reward update(Long id, Reward updates) {
        Reward reward = findById(id);
        
        // TODO: Update fields (could use a mapper library)
        reward.setName(updates.getName());
        reward.setDescription(updates.getDescription());
        reward.setPointCost(updates.getPointCost());
        reward.setQuantity(updates.getQuantity());
        reward.setImageUrl(updates.getImageUrl());
        reward.setCategory(updates.getCategory());
        reward.setIsActive(updates.getIsActive());
        
        return rewardRepository.save(reward);
    }

    /**
     * Soft delete (deactivate) a reward.
     */
    @Transactional
    public void deactivate(Long id) {
        Reward reward = findById(id);
        reward.setIsActive(false);
        rewardRepository.save(reward);
    }
}
```

### Step 3: Create PointsService

**File:** `service/PointsService.java`

```java
package com.company.engagement.service;

import com.company.engagement.entity.PointsLedger;
import com.company.engagement.entity.ReferenceType;
import com.company.engagement.entity.User;
import com.company.engagement.exception.InsufficientPointsException;
import com.company.engagement.repository.PointsLedgerRepository;
import com.company.engagement.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PointsService {

    private final PointsLedgerRepository ledgerRepository;
    private final UserRepository userRepository;

    public PointsService(PointsLedgerRepository ledgerRepository, UserRepository userRepository) {
        this.ledgerRepository = ledgerRepository;
        this.userRepository = userRepository;
    }

    /**
     * Get user's transaction history.
     */
    public List<PointsLedger> getHistory(Long userId) {
        return ledgerRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Get recent transactions (for profile preview).
     */
    public List<PointsLedger> getRecentHistory(Long userId) {
        return ledgerRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);
    }

    /**
     * Deduct points for an order.
     * Called from OrderService within same transaction.
     */
    @Transactional
    public void deductForOrder(User user, int points, Long orderId) {
        // TODO: Validate sufficient points
        if (user.getPointsBalance() < points) {
            throw new InsufficientPointsException(
                "Insufficient points. Required: " + points + ", Available: " + user.getPointsBalance()
            );
        }

        // TODO: Deduct from balance
        user.setPointsBalance(user.getPointsBalance() - points);
        userRepository.save(user);

        // TODO: Create ledger entry
        ledgerRepository.save(PointsLedger.orderRedemption(user, points, orderId));
    }

    /**
     * Refund points for a cancelled order.
     */
    @Transactional
    public void refundForOrder(User user, int points, Long orderId) {
        user.setPointsBalance(user.getPointsBalance() + points);
        userRepository.save(user);
        ledgerRepository.save(PointsLedger.orderCancellation(user, points, orderId));
    }

    /**
     * Award points to a user (admin action).
     */
    @Transactional
    public void awardPoints(User user, int points, String reason, User admin) {
        user.setPointsBalance(user.getPointsBalance() + points);
        userRepository.save(user);
        ledgerRepository.save(PointsLedger.adminAward(user, points, reason, admin));
    }

    /**
     * Verify data integrity.
     */
    public boolean verifyIntegrity(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return false;
        
        Integer calculated = ledgerRepository.sumPointsChangeByUserId(userId);
        return user.getPointsBalance().equals(calculated);
    }
}
```

### Step 4: Create OrderService

**File:** `service/OrderService.java`

```java
package com.company.engagement.service;

import com.company.engagement.entity.*;
import com.company.engagement.exception.InsufficientPointsException;
import com.company.engagement.exception.InvalidOperationException;
import com.company.engagement.exception.ResourceNotFoundException;
import com.company.engagement.repository.OrderRepository;
import com.company.engagement.repository.RewardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final OrderRepository orderRepository;
    private final RewardRepository rewardRepository;
    private final PointsService pointsService;

    public OrderService(OrderRepository orderRepository, 
                        RewardRepository rewardRepository,
                        PointsService pointsService) {
        this.orderRepository = orderRepository;
        this.rewardRepository = rewardRepository;
        this.pointsService = pointsService;
    }

    /**
     * Get orders for a user.
     */
    public List<Order> findByUser(Long userId) {
        return orderRepository.findByUserIdWithItems(userId);
    }

    /**
     * Get order by ID with items.
     */
    public Order findById(Long id) {
        return orderRepository.findByIdWithItems(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    /**
     * Get all orders (admin).
     */
    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    /**
     * Get orders by status (admin).
     */
    public List<Order> findByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    /**
     * Create a new order from cart items.
     * 
     * @param user The user placing the order
     * @param items Map of rewardId -> quantity
     * @param shippingAddress Optional shipping address
     */
    @Transactional
    public Order createOrder(User user, Map<Long, Integer> items, String shippingAddress) {
        // TODO: Create order
        Order order = new Order(user);
        order.setShippingAddress(shippingAddress);

        int totalPoints = 0;

        // TODO: Add each item
        for (Map.Entry<Long, Integer> entry : items.entrySet()) {
            Long rewardId = entry.getKey();
            Integer quantity = entry.getValue();

            Reward reward = rewardRepository.findById(rewardId)
                .orElseThrow(() -> new ResourceNotFoundException("Reward not found: " + rewardId));

            // Check availability
            if (!reward.isAvailable()) {
                throw new InvalidOperationException("Reward not available: " + reward.getName());
            }
            if (reward.getQuantity() < quantity) {
                throw new InvalidOperationException("Insufficient stock for: " + reward.getName());
            }

            // Create order item (snapshots the price)
            OrderItem orderItem = new OrderItem(order, reward, quantity);
            order.addItem(orderItem);
            totalPoints += orderItem.getLineTotal();

            // Decrement inventory
            reward.setQuantity(reward.getQuantity() - quantity);
            rewardRepository.save(reward);
        }

        // TODO: Validate and deduct points
        if (user.getPointsBalance() < totalPoints) {
            throw new InsufficientPointsException(
                "Insufficient points. Required: " + totalPoints + 
                ", Available: " + user.getPointsBalance()
            );
        }

        // Save order first to get ID
        Order savedOrder = orderRepository.save(order);

        // Deduct points with ledger entry
        pointsService.deductForOrder(user, totalPoints, savedOrder.getId());

        return savedOrder;
    }

    /**
     * Update order status (admin).
     */
    @Transactional
    public Order updateStatus(Long orderId, OrderStatus newStatus) {
        Order order = findById(orderId);
        OrderStatus currentStatus = order.getStatus();

        // TODO: Validate status transition
        if (!isValidTransition(currentStatus, newStatus)) {
            throw new InvalidOperationException(
                "Cannot transition from " + currentStatus + " to " + newStatus
            );
        }

        order.setStatus(newStatus);

        // Handle cancellation
        if (newStatus == OrderStatus.CANCELLED && currentStatus != OrderStatus.CANCELLED) {
            cancelOrder(order);
        }

        return orderRepository.save(order);
    }

    /**
     * Handle order cancellation - refund points, restore inventory.
     */
    private void cancelOrder(Order order) {
        // Refund points
        pointsService.refundForOrder(order.getUser(), order.getTotalPoints(), order.getId());

        // Restore inventory
        for (OrderItem item : order.getItems()) {
            Reward reward = item.getReward();
            reward.setQuantity(reward.getQuantity() + item.getQuantity());
            rewardRepository.save(reward);
        }
    }

    /**
     * Validate status transitions.
     */
    private boolean isValidTransition(OrderStatus from, OrderStatus to) {
        return switch (from) {
            case PENDING -> to == OrderStatus.APPROVED || to == OrderStatus.CANCELLED;
            case APPROVED -> to == OrderStatus.SHIPPED || to == OrderStatus.CANCELLED;
            case SHIPPED -> to == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;  // Terminal states
        };
    }
}
```

---

## Verification

- [ ] All 4 services compile without errors
- [ ] Constructor injection used (no @Autowired on fields)
- [ ] @Transactional annotations on write methods
- [ ] @Transactional(readOnly = true) on class or read methods
- [ ] Business rules enforced in service layer

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Service layer responsibilities vs controller/repository
- [ ] Spring's @Transactional annotation
- [ ] Transaction boundaries and rollback
- [ ] Constructor injection pattern
- [ ] Business rule validation in services
- [ ] Coordinating multiple repositories in one transaction
