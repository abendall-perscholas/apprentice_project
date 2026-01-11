# Module 309 - Java EE / Spring Boot
## Applied Learning: Employee Engagement Platform

> **Teaching Philosophy:** This is the core module where students build production-ready backend services. Every concept is demonstrated using platform components they'll implement.

---

## Module Overview

| Lesson | Topic | Platform Application | Days |
|--------|-------|---------------------|------|
| 309.1 | Spring Boot Fundamentals | Application startup, bean lifecycle | 1 |
| 309.2 | Spring IoC & Dependency Injection | Service/Repository wiring | 1 |
| 309.3 | Data Transfer Objects (DTOs) | Request/Response objects | 1 |
| 309.4 | Service Layer Design | Business logic implementation | 2 |
| 309.5 | REST Controllers | API endpoint implementation | 2 |
| 309.6 | Exception Handling | Global error handling with @ControllerAdvice | 1 |
| 309.7 | Spring Security & JWT | Authentication and authorization | 2 |

---

## Lesson 309.1 - Spring Boot Fundamentals

### Learning Objectives
- Understand Spring Boot's opinionated approach
- Explain auto-configuration and starter dependencies
- Trace application startup sequence
- Configure application properties for different environments

### Lecture Content

#### What is Spring Boot?

Spring Boot is **Spring Framework + Conventions + Auto-Configuration**

```
Traditional Spring          Spring Boot
──────────────────          ─────────────
Manual XML config     →     Auto-configuration
Download jars         →     Starter dependencies
Configure server      →     Embedded Tomcat
Deploy WAR file       →     Executable JAR
```

#### Platform Main Application

```java
package com.engagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Entry point for the Employee Engagement Platform.
 * 
 * @SpringBootApplication combines:
 * - @Configuration: This class is a source of bean definitions
 * - @EnableAutoConfiguration: Auto-configure based on classpath
 * - @ComponentScan: Scan com.engagement.* for components
 */
@SpringBootApplication
@EnableJpaAuditing  // Enables @CreatedDate, @LastModifiedDate
public class EngagementApplication {

    public static void main(String[] args) {
        // Bootstrap the application
        SpringApplication.run(EngagementApplication.class, args);
    }
}
```

#### Startup Sequence

```
1. main() called
    ↓
2. SpringApplication.run()
    ↓
3. Create ApplicationContext
    ↓
4. Component Scanning (finds @Service, @Repository, @Controller)
    ↓
5. Auto-Configuration (database, security, web server)
    ↓
6. Bean Creation & Dependency Injection
    ↓
7. Embedded Tomcat starts on port 8080
    ↓
8. Application Ready!
```

#### Profile-Based Configuration

```properties
# application.properties (default)
spring.application.name=engagement-platform
spring.profiles.active=local

# application-local.properties (MySQL via Docker)
spring.datasource.url=jdbc:mysql://localhost:3306/employee_engagement
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update

# application-dev.properties (MySQL on RDS)
spring.datasource.url=jdbc:mysql://dev-rds.amazonaws.com:3306/engagement
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=validate

# application-prod.properties (MySQL on RDS - Production)
spring.datasource.url=jdbc:mysql://prod-rds.amazonaws.com:3306/engagement
spring.jpa.hibernate.ddl-auto=validate
```

#### Running with Different Profiles

```bash
# Local development (MySQL via Docker - start Docker first!)
docker run -d --name mysql-local -p 3306:3306 -e MYSQL_ROOT_PASSWORD=password -e MYSQL_DATABASE=employee_engagement mysql:8.0
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Development environment (MySQL on RDS)
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Or via environment variable
SPRING_PROFILES_ACTIVE=prod java -jar engagement-platform.jar
```

---

## Lesson 309.2 - Spring IoC & Dependency Injection

### Learning Objectives
- Explain Inversion of Control (IoC) principle
- Implement constructor injection
- Understand Spring stereotypes (@Service, @Repository, @Controller)
- Configure beans with @Bean and @Configuration

### Lecture Content

#### The Problem: Tight Coupling

```java
// BAD: Tightly coupled - hard to test, hard to change
@RestController
public class BadOrderController {
    
    // Direct instantiation = TIGHT COUPLING
    private OrderRepository repository = new OrderRepository();
    
    @PostMapping("/orders")
    public Order createOrder(@RequestBody OrderRequest request) {
        // What if I want to use a mock for testing?
        // What if I want to switch to a different repository?
        return repository.save(/* ... */);
    }
}
```

#### The Solution: Dependency Injection

```java
// GOOD: Dependencies are INJECTED, not created
@RestController
@RequestMapping("/api/orders")
public class OrderController {
    
    private final OrderService orderService;
    
    // Constructor Injection - Spring provides the OrderService
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody OrderRequest request) {
        // Use the injected service
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
```

#### Spring Stereotypes

```
@Component          ← Base annotation - generic bean
    │
    ├── @Service     ← Business logic layer
    │
    ├── @Repository  ← Data access layer (+ exception translation)
    │
    └── @Controller  ← Web layer (or @RestController)
```

#### Platform Component Wiring

```java
// Each layer depends on the layer below it

@RestController              // ← Spring creates ONE instance
public class RewardController {
    private final RewardService rewardService;  // ← Injected
}

@Service                     // ← Spring creates ONE instance
public class RewardService {
    private final RewardRepository rewardRepository;  // ← Injected
    private final UserRepository userRepository;      // ← Injected
}

@Repository                  // ← Spring creates ONE instance
public interface RewardRepository extends JpaRepository<Reward, Long> {}
```

#### Visualizing the Container

```
┌─────────────────────────────────────────────────────────────┐
│                  Spring IoC Container                       │
├─────────────────────────────────────────────────────────────┤
│                                                             │
│   ┌─────────────────┐     ┌──────────────────┐             │
│   │ RewardController│────→│  RewardService   │             │
│   └─────────────────┘     └────────┬─────────┘             │
│                                    │                        │
│                     ┌──────────────┼──────────────┐        │
│                     │              │              │        │
│                     ▼              ▼              ▼        │
│          ┌────────────────┐ ┌────────────┐ ┌───────────┐   │
│          │RewardRepository│ │UserRepository│ │PointsLedger│   │
│          └────────────────┘ └────────────┘ │Repository │   │
│                                            └───────────┘   │
└─────────────────────────────────────────────────────────────┘
```

#### Bean Lifecycle

```java
@Service
public class RewardService {
    
    private final RewardRepository repository;
    
    // 1. Bean instantiation (constructor)
    public RewardService(RewardRepository repository) {
        this.repository = repository;
        System.out.println("RewardService created!");
    }
    
    // 2. After all dependencies injected
    @PostConstruct
    public void init() {
        System.out.println("RewardService initialized!");
    }
    
    // 3. Before container shutdown
    @PreDestroy
    public void cleanup() {
        System.out.println("RewardService shutting down!");
    }
}
```

---

## Lesson 309.3 - Data Transfer Objects (DTOs)

### Learning Objectives
- Explain why DTOs are necessary
- Design request and response DTOs
- Implement validation with Bean Validation
- Convert between entities and DTOs

### Lecture Content

#### Why Not Return Entities Directly?

```java
// DANGEROUS: Exposing entity directly
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    return userRepository.findById(id).orElseThrow();
}

// Response exposes EVERYTHING:
{
    "id": 1,
    "email": "john@company.com",
    "passwordHash": "$2a$10$...",  // SECURITY RISK!
    "pointsBalance": 1000,
    "role": "EMPLOYEE",
    "orders": [...]  // N+1 query problem!
}
```

#### DTOs Provide Control

```java
// SAFE: Return only what's needed
public record UserResponse(
    Long id,
    String email,
    String fullName,
    int pointsBalance,
    String role
) {
    // Factory method from entity
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFullName(),
            user.getPointsBalance(),
            user.getRole().name()
        );
    }
}
```

#### Platform Request DTOs with Validation

```java
package com.engagement.dto.request;

import jakarta.validation.constraints.*;

/**
 * Request to award points to an employee.
 */
public record AwardPointsRequest(
    
    @NotNull(message = "User ID is required")
    Long userId,
    
    @Positive(message = "Points must be positive")
    @Max(value = 10000, message = "Cannot award more than 10,000 points at once")
    int points,
    
    @NotBlank(message = "Reason is required")
    @Size(min = 10, max = 500, message = "Reason must be 10-500 characters")
    String reason
) {}
```

```java
/**
 * Request to create a new reward.
 */
public record CreateRewardRequest(
    
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100)
    String name,
    
    @Size(max = 1000)
    String description,
    
    @Positive(message = "Point cost must be positive")
    int pointCost,
    
    @PositiveOrZero(message = "Quantity cannot be negative")
    int quantity,
    
    @NotBlank(message = "Category is required")
    String category
) {}
```

```java
/**
 * Request to place an order.
 */
public record CreateOrderRequest(
    
    @NotEmpty(message = "Order must contain at least one item")
    @Size(max = 10, message = "Cannot order more than 10 items at once")
    List<@Valid OrderItemRequest> items
) {}

public record OrderItemRequest(
    
    @NotNull(message = "Reward ID is required")
    Long rewardId,
    
    @Positive(message = "Quantity must be at least 1")
    @Max(value = 5, message = "Cannot order more than 5 of the same reward")
    int quantity
) {}
```

#### Platform Response DTOs

```java
package com.engagement.dto.response;

import java.time.LocalDateTime;
import java.util.List;

/**
 * User profile response (for current user or admin view).
 */
public record UserResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    String fullName,
    String role,
    int pointsBalance,
    boolean isActive,
    LocalDateTime createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getFullName(),
            user.getRole().name(),
            user.getPointsBalance(),
            user.getIsActive(),
            user.getCreatedAt()
        );
    }
}

/**
 * Reward listing response.
 */
public record RewardResponse(
    Long id,
    String name,
    String description,
    int pointCost,
    int quantityAvailable,
    String category,
    boolean isAvailable
) {
    public static RewardResponse from(Reward reward) {
        return new RewardResponse(
            reward.getId(),
            reward.getName(),
            reward.getDescription(),
            reward.getPointCost(),
            reward.getQuantity(),
            reward.getCategory(),
            reward.isAvailable()
        );
    }
}

/**
 * Order summary with items.
 */
public record OrderResponse(
    Long id,
    Long userId,
    String userName,
    int totalPoints,
    String status,
    List<OrderItemResponse> items,
    LocalDateTime createdAt
) {
    public static OrderResponse from(Order order) {
        return new OrderResponse(
            order.getId(),
            order.getUser().getId(),
            order.getUser().getFullName(),
            order.getTotalPoints(),
            order.getStatus().name(),
            order.getItems().stream()
                .map(OrderItemResponse::from)
                .toList(),
            order.getCreatedAt()
        );
    }
}

public record OrderItemResponse(
    Long rewardId,
    String rewardName,
    int quantity,
    int pointsEach,
    int subtotal
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
            item.getReward().getId(),
            item.getReward().getName(),
            item.getQuantity(),
            item.getPointsEach(),
            item.getQuantity() * item.getPointsEach()
        );
    }
}
```

---

## Lesson 309.4 - Service Layer Design

### Learning Objectives
- Design service classes with single responsibility
- Implement business logic separate from controllers
- Use @Transactional appropriately
- Handle business rule validation

### Lecture Content

#### Service Layer Responsibilities

```
┌──────────────────────────────────────────────────────────────┐
│                     Service Layer                            │
├──────────────────────────────────────────────────────────────┤
│  ✓ Business logic and rules                                 │
│  ✓ Transaction management                                   │
│  ✓ Coordination between repositories                        │
│  ✓ DTO ↔ Entity conversion                                  │
│  ✓ Authorization checks (is user allowed?)                  │
│  ✗ HTTP concerns (request/response, status codes)           │
│  ✗ SQL queries (that's repository's job)                    │
└──────────────────────────────────────────────────────────────┘
```

#### Platform UserService Implementation

```java
package com.engagement.service;

import com.engagement.dto.request.CreateUserRequest;
import com.engagement.dto.request.UpdateUserRequest;
import com.engagement.dto.response.UserResponse;
import com.engagement.exception.DuplicateEmailException;
import com.engagement.exception.ResourceNotFoundException;
import com.engagement.model.entity.User;
import com.engagement.model.enums.Role;
import com.engagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)  // Default to read-only transactions
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    /**
     * Get all active employees (admin only).
     */
    public List<UserResponse> getAllActiveEmployees() {
        return userRepository.findAllActiveEmployees()
                .stream()
                .map(UserResponse::from)
                .toList();
    }
    
    /**
     * Get user by ID.
     */
    public UserResponse getUserById(Long id) {
        User user = findUserOrThrow(id);
        return UserResponse.from(user);
    }
    
    /**
     * Create a new employee.
     */
    @Transactional  // Write transaction
    public UserResponse createEmployee(CreateUserRequest request) {
        // Business rule: email must be unique
        validateEmailNotTaken(request.email());
        
        User user = User.builder()
                .email(request.email().toLowerCase())
                .passwordHash(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .role(Role.EMPLOYEE)
                .pointsBalance(0)
                .isActive(true)
                .build();
        
        User saved = userRepository.save(user);
        return UserResponse.from(saved);
    }
    
    /**
     * Update user profile.
     */
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        User user = findUserOrThrow(id);
        
        // Only update fields that are provided
        if (request.firstName() != null) {
            user.setFirstName(request.firstName());
        }
        if (request.lastName() != null) {
            user.setLastName(request.lastName());
        }
        
        // No need to call save() - JPA detects changes automatically
        return UserResponse.from(user);
    }
    
    /**
     * Deactivate user (soft delete).
     */
    @Transactional
    public void deactivateUser(Long id) {
        User user = findUserOrThrow(id);
        user.setIsActive(false);
    }
    
    // ========== Helper Methods ==========
    
    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
    
    private void validateEmailNotTaken(String email) {
        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new DuplicateEmailException(email);
        }
    }
}
```

#### Platform PointsService Implementation

```java
package com.engagement.service;

import com.engagement.exception.InsufficientPointsException;
import com.engagement.exception.ResourceNotFoundException;
import com.engagement.model.entity.PointsLedger;
import com.engagement.model.entity.User;
import com.engagement.repository.PointsLedgerRepository;
import com.engagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PointsService {
    
    private final UserRepository userRepository;
    private final PointsLedgerRepository ledgerRepository;
    
    /**
     * Award points to an employee (admin only).
     * 
     * Business rules:
     * - Points must be positive
     * - User must be active
     * - Creates audit trail in ledger
     */
    @Transactional
    public User awardPoints(Long userId, int points, String reason, Long adminId) {
        if (points <= 0) {
            throw new IllegalArgumentException("Points must be positive");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", adminId));
        
        // Update balance
        user.addPoints(points);
        
        // Create audit entry
        PointsLedger ledger = PointsLedger.forAward(user, points, reason, admin);
        ledgerRepository.save(ledger);
        
        return user;
    }
    
    /**
     * Deduct points for an order.
     * 
     * Business rules:
     * - User must have sufficient balance
     * - Creates audit trail in ledger
     */
    @Transactional
    public void deductPointsForOrder(Long userId, int points, Long orderId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        // Business rule validation
        if (!user.canAfford(points)) {
            throw new InsufficientPointsException(
                    user.getPointsBalance(), 
                    points
            );
        }
        
        // Update balance
        user.deductPoints(points);
        
        // Create audit entry (negative points)
        PointsLedger ledger = PointsLedger.forRedemption(user, points, orderId);
        ledgerRepository.save(ledger);
    }
    
    /**
     * Refund points for cancelled order.
     */
    @Transactional
    public void refundPoints(Long userId, int points, Long orderId, Long adminId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin", adminId));
        
        user.addPoints(points);
        
        PointsLedger ledger = PointsLedger.forRefund(user, points, orderId, admin);
        ledgerRepository.save(ledger);
    }
}
```

#### Platform OrderService Implementation

```java
package com.engagement.service;

import com.engagement.dto.request.CreateOrderRequest;
import com.engagement.dto.request.OrderItemRequest;
import com.engagement.dto.response.OrderResponse;
import com.engagement.exception.*;
import com.engagement.model.entity.*;
import com.engagement.model.enums.OrderStatus;
import com.engagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final RewardRepository rewardRepository;
    private final UserRepository userRepository;
    private final PointsService pointsService;
    
    /**
     * Place a new order.
     * 
     * Business rules:
     * - User must have sufficient points
     * - All rewards must be available and in stock
     * - Atomically deducts points and creates order
     */
    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        
        // Build order with items
        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        
        int totalPoints = 0;
        
        for (OrderItemRequest itemRequest : request.items()) {
            Reward reward = rewardRepository.findById(itemRequest.rewardId())
                    .orElseThrow(() -> new ResourceNotFoundException("Reward", itemRequest.rewardId()));
            
            // Validate availability
            if (!reward.isAvailable()) {
                throw new RewardUnavailableException(reward.getName());
            }
            if (reward.getQuantity() < itemRequest.quantity()) {
                throw new InsufficientStockException(reward.getName(), reward.getQuantity());
            }
            
            // Create order item
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .reward(reward)
                    .quantity(itemRequest.quantity())
                    .pointsEach(reward.getPointCost())
                    .build();
            
            order.addItem(item);
            totalPoints += item.getQuantity() * item.getPointsEach();
            
            // Reduce stock
            reward.decreaseQuantity(itemRequest.quantity());
        }
        
        order.setTotalPoints(totalPoints);
        
        // Validate and deduct points (throws if insufficient)
        pointsService.deductPointsForOrder(userId, totalPoints, order.getId());
        
        Order saved = orderRepository.save(order);
        return OrderResponse.from(saved);
    }
    
    /**
     * Get orders for a user.
     */
    public List<OrderResponse> getOrdersByUser(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(OrderResponse::from)
                .toList();
    }
    
    /**
     * Cancel a pending order (refunds points).
     */
    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long adminId, String reason) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        
        if (!order.canBeCancelled()) {
            throw new InvalidOrderStateException(
                    "Cannot cancel order in state: " + order.getStatus()
            );
        }
        
        // Refund points
        pointsService.refundPoints(
                order.getUser().getId(),
                order.getTotalPoints(),
                orderId,
                adminId
        );
        
        // Restore stock
        for (OrderItem item : order.getItems()) {
            item.getReward().increaseQuantity(item.getQuantity());
        }
        
        order.transitionTo(OrderStatus.CANCELLED);
        
        return OrderResponse.from(order);
    }
}
```

---

## Lesson 309.5 - REST Controllers

### Learning Objectives
- Design RESTful API endpoints
- Implement controllers with proper HTTP methods
- Apply request validation
- Return appropriate status codes

### Lecture Content

#### REST Controller Anatomy

```java
@RestController                // Returns JSON, not HTML views
@RequestMapping("/api/users")  // Base path for all endpoints
@RequiredArgsConstructor       // Lombok constructor injection
public class UserController {
    
    private final UserService userService;
    
    @GetMapping              // GET /api/users
    @GetMapping("/{id}")     // GET /api/users/123
    @PostMapping             // POST /api/users
    @PutMapping("/{id}")     // PUT /api/users/123
    @DeleteMapping("/{id}")  // DELETE /api/users/123
}
```

#### Platform UserController

```java
package com.engagement.controller;

import com.engagement.dto.request.CreateUserRequest;
import com.engagement.dto.request.UpdateUserRequest;
import com.engagement.dto.response.UserResponse;
import com.engagement.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * Get all active employees.
     * 
     * GET /api/users
     * Role: ADMIN only
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponse> getAllEmployees() {
        return userService.getAllActiveEmployees();
    }
    
    /**
     * Get current user's profile.
     * 
     * GET /api/users/me
     * Role: Any authenticated user
     */
    @GetMapping("/me")
    public UserResponse getCurrentUser(
            @AuthenticationPrincipal Long userId) {
        return userService.getUserById(userId);
    }
    
    /**
     * Get user by ID.
     * 
     * GET /api/users/{id}
     * Role: ADMIN only
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponse getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
    
    /**
     * Create new employee.
     * 
     * POST /api/users
     * Role: ADMIN only
     * 
     * @param request Validated request body
     * @return Created user with 201 status
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createEmployee(
            @Valid @RequestBody CreateUserRequest request) {
        UserResponse created = userService.createEmployee(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }
    
    /**
     * Update user profile.
     * 
     * PUT /api/users/{id}
     * Role: User themselves OR ADMIN
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal")
    public UserResponse updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        return userService.updateUser(id, request);
    }
    
    /**
     * Deactivate user.
     * 
     * DELETE /api/users/{id}
     * Role: ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
    }
}
```

#### Platform RewardController

```java
package com.engagement.controller;

import com.engagement.dto.request.CreateRewardRequest;
import com.engagement.dto.request.UpdateRewardRequest;
import com.engagement.dto.response.RewardResponse;
import com.engagement.service.RewardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
public class RewardController {
    
    private final RewardService rewardService;
    
    /**
     * Get all available rewards.
     * 
     * GET /api/rewards
     * Role: Any authenticated user
     */
    @GetMapping
    public List<RewardResponse> getAvailableRewards() {
        return rewardService.getAllAvailableRewards();
    }
    
    /**
     * Get rewards affordable for current user.
     * 
     * GET /api/rewards/affordable
     * Role: EMPLOYEE
     */
    @GetMapping("/affordable")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<RewardResponse> getAffordableRewards(
            @AuthenticationPrincipal Long userId) {
        return rewardService.getAffordableRewards(userId);
    }
    
    /**
     * Get single reward details.
     * 
     * GET /api/rewards/{id}
     */
    @GetMapping("/{id}")
    public RewardResponse getReward(@PathVariable Long id) {
        return rewardService.getRewardById(id);
    }
    
    /**
     * Create new reward.
     * 
     * POST /api/rewards
     * Role: ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RewardResponse> createReward(
            @Valid @RequestBody CreateRewardRequest request) {
        RewardResponse created = rewardService.createReward(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Update reward.
     * 
     * PUT /api/rewards/{id}
     * Role: ADMIN only
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RewardResponse updateReward(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRewardRequest request) {
        return rewardService.updateReward(id, request);
    }
    
    /**
     * Delete reward.
     * 
     * DELETE /api/rewards/{id}
     * Role: ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteReward(@PathVariable Long id) {
        rewardService.deleteReward(id);
    }
}
```

#### Platform OrderController

```java
package com.engagement.controller;

import com.engagement.dto.request.CreateOrderRequest;
import com.engagement.dto.response.OrderResponse;
import com.engagement.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    
    private final OrderService orderService;
    
    /**
     * Get current user's orders.
     * 
     * GET /api/orders
     * Role: EMPLOYEE
     */
    @GetMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public List<OrderResponse> getMyOrders(
            @AuthenticationPrincipal Long userId) {
        return orderService.getOrdersByUser(userId);
    }
    
    /**
     * Get all orders (admin view).
     * 
     * GET /api/orders/all
     * Role: ADMIN only
     */
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderResponse> getAllOrders(
            @RequestParam(required = false) String status) {
        return orderService.getAllOrders(status);
    }
    
    /**
     * Place a new order.
     * 
     * POST /api/orders
     * Role: EMPLOYEE
     */
    @PostMapping
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody CreateOrderRequest request) {
        OrderResponse created = orderService.createOrder(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * Get single order.
     * 
     * GET /api/orders/{id}
     * Role: Order owner OR ADMIN
     */
    @GetMapping("/{id}")
    public OrderResponse getOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long userId) {
        return orderService.getOrderById(id, userId);
    }
    
    /**
     * Cancel order.
     * 
     * POST /api/orders/{id}/cancel
     * Role: ADMIN only
     */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse cancelOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long adminId,
            @RequestParam String reason) {
        return orderService.cancelOrder(id, adminId, reason);
    }
    
    /**
     * Approve order.
     * 
     * POST /api/orders/{id}/approve
     * Role: ADMIN only
     */
    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse approveOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal Long adminId) {
        return orderService.approveOrder(id, adminId);
    }
}
```

#### HTTP Status Code Reference

```
2xx Success
───────────────────────────────────
200 OK           - GET success, PUT success
201 Created      - POST success (new resource)
204 No Content   - DELETE success

4xx Client Errors
───────────────────────────────────
400 Bad Request  - Validation failed
401 Unauthorized - Not logged in
403 Forbidden    - Logged in but not allowed
404 Not Found    - Resource doesn't exist
409 Conflict     - Duplicate email, state conflict

5xx Server Errors
───────────────────────────────────
500 Internal     - Unexpected error
```

---

## Lesson 309.6 - Exception Handling

### Learning Objectives
- Create custom exception classes
- Implement global exception handling with @ControllerAdvice
- Return consistent error responses
- Log exceptions appropriately

### Lecture Content

#### The Problem: Unhandled Exceptions

```json
// Without proper handling, Spring returns ugly stack traces
{
    "timestamp": "2024-01-15T10:30:00.000+00:00",
    "status": 500,
    "error": "Internal Server Error",
    "trace": "com.engagement.exception.ResourceNotFoundException: User not found with id: 999\n\tat com.engagement.service.UserService.findUserOrThrow..."
}
```

#### Custom Exception Classes

```java
package com.engagement.exception;

/**
 * Base exception for all platform exceptions.
 */
public abstract class EngagementException extends RuntimeException {
    
    public EngagementException(String message) {
        super(message);
    }
    
    public EngagementException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public abstract int getStatusCode();
}
```

```java
/**
 * Resource not found (404).
 */
public class ResourceNotFoundException extends EngagementException {
    
    public ResourceNotFoundException(String resourceType, Long id) {
        super(String.format("%s not found with id: %d", resourceType, id));
    }
    
    @Override
    public int getStatusCode() {
        return 404;
    }
}
```

```java
/**
 * Insufficient points balance (400).
 */
public class InsufficientPointsException extends EngagementException {
    
    private final int currentBalance;
    private final int requestedAmount;
    
    public InsufficientPointsException(int currentBalance, int requestedAmount) {
        super(String.format(
                "Insufficient points. Current balance: %d, Requested: %d",
                currentBalance, requestedAmount
        ));
        this.currentBalance = currentBalance;
        this.requestedAmount = requestedAmount;
    }
    
    @Override
    public int getStatusCode() {
        return 400;
    }
    
    // Getters for including in response
    public int getCurrentBalance() { return currentBalance; }
    public int getRequestedAmount() { return requestedAmount; }
}
```

```java
/**
 * Duplicate email (409).
 */
public class DuplicateEmailException extends EngagementException {
    
    public DuplicateEmailException(String email) {
        super("Email already registered: " + email);
    }
    
    @Override
    public int getStatusCode() {
        return 409;  // Conflict
    }
}
```

```java
/**
 * Invalid order state transition (400).
 */
public class InvalidOrderStateException extends EngagementException {
    
    public InvalidOrderStateException(String message) {
        super(message);
    }
    
    @Override
    public int getStatusCode() {
        return 400;
    }
}
```

#### Standardized Error Response

```java
package com.engagement.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Consistent error response format for all API errors.
 */
public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    List<FieldError> fieldErrors  // For validation errors
) {
    public record FieldError(
        String field,
        String message,
        Object rejectedValue
    ) {}
    
    // Factory for simple errors
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(
            LocalDateTime.now(),
            status,
            error,
            message,
            path,
            null
        );
    }
    
    // Factory for validation errors
    public static ErrorResponse withFieldErrors(
            int status, 
            String message, 
            String path,
            List<FieldError> fieldErrors) {
        return new ErrorResponse(
            LocalDateTime.now(),
            status,
            "Validation Failed",
            message,
            path,
            fieldErrors
        );
    }
}
```

#### Global Exception Handler

```java
package com.engagement.exception;

import com.engagement.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Centralized exception handling for all controllers.
 * 
 * @ControllerAdvice - Applies to all @RestController classes
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    
    /**
     * Handle custom platform exceptions.
     */
    @ExceptionHandler(EngagementException.class)
    public ResponseEntity<ErrorResponse> handleEngagementException(
            EngagementException ex,
            HttpServletRequest request) {
        
        log.warn("Business exception: {} - {}", 
                ex.getClass().getSimpleName(), ex.getMessage());
        
        ErrorResponse error = ErrorResponse.of(
                ex.getStatusCode(),
                ex.getClass().getSimpleName(),
                ex.getMessage(),
                request.getRequestURI()
        );
        
        return ResponseEntity
                .status(ex.getStatusCode())
                .body(error);
    }
    
    /**
     * Handle validation errors from @Valid.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        
        BindingResult bindingResult = ex.getBindingResult();
        
        List<ErrorResponse.FieldError> fieldErrors = bindingResult
                .getFieldErrors()
                .stream()
                .map(fe -> new ErrorResponse.FieldError(
                        fe.getField(),
                        fe.getDefaultMessage(),
                        fe.getRejectedValue()
                ))
                .toList();
        
        ErrorResponse error = ErrorResponse.withFieldErrors(
                400,
                "Validation failed for " + fieldErrors.size() + " field(s)",
                request.getRequestURI(),
                fieldErrors
        );
        
        return ResponseEntity.badRequest().body(error);
    }
    
    /**
     * Handle access denied (403).
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request) {
        
        log.warn("Access denied: {} to {}", 
                request.getRemoteUser(), request.getRequestURI());
        
        ErrorResponse error = ErrorResponse.of(
                403,
                "Forbidden",
                "You don't have permission to access this resource",
                request.getRequestURI()
        );
        
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }
    
    /**
     * Handle any unexpected exceptions (500).
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex,
            HttpServletRequest request) {
        
        // Log the full stack trace for debugging
        log.error("Unexpected error on {}: {}", 
                request.getRequestURI(), ex.getMessage(), ex);
        
        // Don't expose internal details to client
        ErrorResponse error = ErrorResponse.of(
                500,
                "Internal Server Error",
                "An unexpected error occurred. Please try again later.",
                request.getRequestURI()
        );
        
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error);
    }
}
```

#### Example Error Responses

```json
// ResourceNotFoundException (404)
{
    "timestamp": "2024-01-15T10:30:00",
    "status": 404,
    "error": "ResourceNotFoundException",
    "message": "User not found with id: 999",
    "path": "/api/users/999",
    "fieldErrors": null
}

// Validation Error (400)
{
    "timestamp": "2024-01-15T10:30:00",
    "status": 400,
    "error": "Validation Failed",
    "message": "Validation failed for 2 field(s)",
    "path": "/api/users",
    "fieldErrors": [
        {
            "field": "email",
            "message": "must not be blank",
            "rejectedValue": ""
        },
        {
            "field": "password",
            "message": "must be at least 8 characters",
            "rejectedValue": "123"
        }
    ]
}

// InsufficientPointsException (400)
{
    "timestamp": "2024-01-15T10:30:00",
    "status": 400,
    "error": "InsufficientPointsException",
    "message": "Insufficient points. Current balance: 500, Requested: 1000",
    "path": "/api/orders",
    "fieldErrors": null
}
```

---

## Lesson 309.7 - Spring Security & JWT

### Learning Objectives
- Configure Spring Security for REST APIs
- Implement JWT token generation and validation
- Apply role-based access control
- Protect endpoints with method security

### Lecture Content

#### Security Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                        Request Flow                                  │
├─────────────────────────────────────────────────────────────────────┤
│                                                                      │
│   Client Request                                                     │
│        │                                                             │
│        ▼                                                             │
│   ┌─────────────────────────┐                                       │
│   │  JwtAuthenticationFilter │  ← Extracts & validates JWT          │
│   └────────────┬────────────┘                                       │
│                │ (authenticated)                                     │
│                ▼                                                     │
│   ┌─────────────────────────┐                                       │
│   │  Authorization Check     │  ← @PreAuthorize checks role         │
│   └────────────┬────────────┘                                       │
│                │ (authorized)                                        │
│                ▼                                                     │
│   ┌─────────────────────────┐                                       │
│   │      Controller          │  ← Business logic executes           │
│   └─────────────────────────┘                                       │
│                                                                      │
└─────────────────────────────────────────────────────────────────────┘
```

#### JWT Token Structure

```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.
eyJzdWIiOiIxIiwiZW1haWwiOiJqb2huQGNvbXBhbnkuY29tIiwicm9sZSI6IkVNUExPWUVFIiwiaWF0IjoxNzA1MzE0MjAwLCJleHAiOjE3MDUzMTc4MDB9.
s7u8bHKmZPsKfZvI3FzL2r4tYnA9OqMjH6xK8wE1cXg

Header.Payload.Signature
```

```json
// Decoded Payload
{
    "sub": "1",                      // User ID
    "email": "john@company.com",
    "role": "EMPLOYEE",
    "iat": 1705314200,              // Issued at
    "exp": 1705317800               // Expires at (1 hour later)
}
```

#### Security Configuration

```java
package com.engagement.config;

import com.engagement.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity  // Enables @PreAuthorize
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF (not needed for stateless JWT)
            .csrf(csrf -> csrf.disable())
            
            // Stateless session (no server-side sessions)
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Authorization rules
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                
                // All other endpoints require authentication
                .anyRequest().authenticated()
            )
            
            // Add JWT filter before Spring's default filter
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
```

#### JWT Service

```java
package com.engagement.security;

import com.engagement.model.entity.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
    
    @Value("${jwt.secret}")
    private String secretKey;
    
    @Value("${jwt.expiration}")
    private long expirationMs;  // e.g., 3600000 = 1 hour
    
    /**
     * Generate JWT token for authenticated user.
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);
        
        return Jwts.builder()
                .setSubject(user.getId().toString())
                .claim("email", user.getEmail())
                .claim("role", user.getRole().name())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * Extract user ID from token.
     */
    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return Long.parseLong(claims.getSubject());
    }
    
    /**
     * Extract role from token.
     */
    public String extractRole(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("role", String.class);
    }
    
    /**
     * Validate token.
     */
    public boolean isTokenValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }
    
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes());
    }
}
```

#### JWT Authentication Filter

```java
package com.engagement.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        // Extract Authorization header
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String token = authHeader.substring(7);  // Remove "Bearer "
        
        if (jwtService.isTokenValid(token)) {
            Long userId = jwtService.extractUserId(token);
            String role = jwtService.extractRole(token);
            
            // Create authentication with user ID as principal
            UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(
                            userId,  // Principal - accessible via @AuthenticationPrincipal
                            null,    // Credentials (not needed after authentication)
                            List.of(new SimpleGrantedAuthority("ROLE_" + role))
                    );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }
        
        filterChain.doFilter(request, response);
    }
}
```

#### Auth Controller

```java
package com.engagement.controller;

import com.engagement.dto.request.LoginRequest;
import com.engagement.dto.request.RegisterRequest;
import com.engagement.dto.response.AuthResponse;
import com.engagement.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * Login with email and password.
     * 
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
    
    /**
     * Register new employee (public for demo, usually admin-only).
     * 
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
```

```java
// DTOs
public record LoginRequest(
    @NotBlank String email,
    @NotBlank String password
) {}

public record RegisterRequest(
    @Email @NotBlank String email,
    @Size(min = 8) String password,
    @NotBlank String firstName,
    @NotBlank String lastName
) {}

public record AuthResponse(
    String token,
    String tokenType,
    Long expiresIn,
    UserResponse user
) {}
```

#### Role-Based Access Control

```java
// Method-level security with @PreAuthorize

// Admin only
@PreAuthorize("hasRole('ADMIN')")
public void adminOnlyMethod() { }

// Employee only
@PreAuthorize("hasRole('EMPLOYEE')")
public void employeeOnlyMethod() { }

// Either role
@PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
public void anyAuthenticatedMethod() { }

// Owner or admin
@PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal")
public void ownerOrAdmin(@PathVariable Long userId) { }

// Custom expression
@PreAuthorize("@securityService.canAccessOrder(#orderId, authentication.principal)")
public void customCheck(@PathVariable Long orderId) { }
```

#### Rate Limiting for Authentication Endpoints

Rate limiting prevents brute-force attacks on login endpoints by restricting how many requests a client can make in a given time period.

**Why Rate Limiting Matters:**

```
Without Rate Limiting                With Rate Limiting
────────────────────                ──────────────────
Attacker tries 1000 passwords/sec   Max 10 attempts per minute
Account gets compromised            Attacker blocked, account safe
Server overwhelmed (DDoS)           Server protected from abuse
```

**⚠️ CRITICAL: Why In-Memory Rate Limiting FAILS in Production:**

```
❌ IN-MEMORY RATE LIMITING (Don't teach this!)

    ┌──────────────┐     ┌──────────────┐
    │   Server 1   │     │   Server 2   │
    │ Map<IP, 5>   │     │ Map<IP, 5>   │  ← Each server has its own counter!
    └──────────────┘     └──────────────┘
           │                    │
           └────────┬───────────┘
                    │
    Attacker gets 5 + 5 = 10 requests instead of 5!
    More servers = More requests allowed!
    Server restart = Counters reset = Attack window!

✅ REDIS-BACKED RATE LIMITING (Production-Ready)

    ┌──────────────┐     ┌──────────────┐
    │   Server 1   │     │   Server 2   │
    └──────┬───────┘     └──────┬───────┘
           │                    │
           └────────┬───────────┘
                    │
             ┌──────▼──────┐
             │    Redis    │ ← Single source of truth!
             │  IP: 5 left │
             └─────────────┘
    
    All servers share the same counter
    Survives server restarts
    Scales horizontally
```

**Implementation with Bucket4j + Redis:**

Add dependencies to `pom.xml`:
```xml
<!-- Spring Data Redis -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>

<!-- Bucket4j Core -->
<dependency>
    <groupId>com.bucket4j</groupId>
    <artifactId>bucket4j-core</artifactId>
    <version>8.7.0</version>
</dependency>

<!-- Bucket4j Redis Integration -->
<dependency>
    <groupId>com.bucket4j</groupId>
    <artifactId>bucket4j-redis</artifactId>
    <version>8.7.0</version>
</dependency>
```

**Redis Configuration:**

```java
@Configuration
public class RedisConfig {
    
    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;
    
    @Value("${spring.data.redis.port:6379}")
    private int redisPort;
    
    @Bean
    public RedisClient redisClient() {
        return RedisClient.create(RedisURI.builder()
            .withHost(redisHost)
            .withPort(redisPort)
            .build());
    }
    
    @Bean
    public StatefulRedisConnection<String, byte[]> rateLimitConnection(RedisClient redisClient) {
        return redisClient.connect(RedisCodec.of(StringCodec.UTF8, ByteArrayCodec.INSTANCE));
    }
}
```

**Rate Limiting Filter (Production-Ready):**

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitingFilter extends OncePerRequestFilter {
    
    private final StatefulRedisConnection<String, byte[]> redisConnection;
    
    @Value("${rate-limit.requests:10}")
    private int maxRequests;
    
    @Value("${rate-limit.window-seconds:60}")
    private int windowSeconds;
    
    private ProxyManager<String> proxyManager;
    
    @PostConstruct
    public void init() {
        // Initialize Bucket4j with Redis backend
        this.proxyManager = LettuceBasedProxyManager.builderFor(redisConnection)
            .withExpirationStrategy(
                LettuceBasedProxyManager.ExpirationAfterWriteStrategy
                    .basedOnTimeForRefillingBucketUpToMax(Duration.ofSeconds(windowSeconds * 2))
            )
            .build();
    }
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        // Only rate limit authentication endpoints
        if (!request.getRequestURI().startsWith("/api/auth")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String clientIp = getClientIp(request);
        String bucketKey = "rate:limit:" + clientIp;
        
        // Get bucket from Redis (creates if not exists)
        Bucket bucket = proxyManager.builder()
            .build(bucketKey, () -> BucketConfiguration.builder()
                .addLimit(Bandwidth.classic(maxRequests, 
                    Refill.greedy(maxRequests, Duration.ofSeconds(windowSeconds))))
                .build());
        
        if (bucket.tryConsume(1)) {
            // Add rate limit headers for transparency
            response.setHeader("X-RateLimit-Remaining", 
                String.valueOf(bucket.getAvailableTokens()));
            filterChain.doFilter(request, response);
        } else {
            // Rate limit exceeded
            log.warn("Rate limit exceeded for IP: {}", clientIp);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(windowSeconds));
            response.setContentType("application/json");
            response.getWriter().write("""
                {
                    "error": "Too many requests",
                    "message": "Rate limit exceeded. Try again later.",
                    "retryAfter": %d
                }
                """.formatted(windowSeconds));
        }
    }
    
    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        return (xff != null) ? xff.split(",")[0].trim() : request.getRemoteAddr();
    }
}
```

**Application Properties:**

```properties
# application-local.properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
rate-limit.requests=10
rate-limit.window-seconds=60

# application-prod.properties (AWS ElastiCache)
spring.data.redis.host=${REDIS_HOST}
spring.data.redis.port=6379
spring.data.redis.password=${REDIS_PASSWORD}
spring.data.redis.ssl.enabled=true
rate-limit.requests=10
rate-limit.window-seconds=60
```

**Local Development Setup:**

```bash
# Start Redis in Docker
docker run -d --name redis-local -p 6379:6379 redis:7-alpine

# Verify Redis is running
docker exec redis-local redis-cli ping
# Should return: PONG
```

**Register Rate Limiting Filter in Security Config:**

```java
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    
    private final JwtAuthenticationFilter jwtAuthFilter;
    private final RateLimitingFilter rateLimitingFilter;
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Add rate limiting BEFORE authentication
            .addFilterBefore(rateLimitingFilter, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
            
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .anyRequest().authenticated()
            );
        
        return http.build();
    }
}
```

**AWS ElastiCache Setup:**

When deploying to AWS, use ElastiCache for Redis instead of self-managed Redis:

```hcl
# Terraform - elasticache.tf
resource "aws_elasticache_replication_group" "redis" {
  replication_group_id = "engagement-redis"
  description          = "Redis for rate limiting"
  
  engine               = "redis"
  engine_version       = "7.0"
  node_type            = "cache.t3.micro"
  num_cache_clusters   = 1  # 2 for production
  
  subnet_group_name    = aws_elasticache_subnet_group.redis.name
  security_group_ids   = [aws_security_group.redis.id]
  
  transit_encryption_enabled = true
  at_rest_encryption_enabled = true
}
```

**Testing Rate Limiting:**

```java
@SpringBootTest
@AutoConfigureMockMvc
class RateLimitingTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void shouldBlockAfterExceedingRateLimit() throws Exception {
        String loginJson = """
            {"email": "test@example.com", "password": "wrongpassword"}
            """;
        
        // First 10 requests should succeed (even with wrong password, they're processed)
        for (int i = 0; i < 10; i++) {
            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(loginJson))
                .andExpect(status().isUnauthorized());  // Wrong password, but not rate limited
        }
        
        // 11th request should be rate limited
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(loginJson))
            .andExpect(status().isTooManyRequests())
            .andExpect(jsonPath("$.error").value("Too Many Requests"))
            .andExpect(header().exists("Retry-After"));
    }
}
```

---

## Module 309 Labs Summary

### Lab 309.1 - Spring Boot Setup
- Create new Spring Boot project from start.spring.io
- Start MySQL with Docker
- Configure datasource properties
- Run application and verify startup

### Lab 309.2 - Dependency Injection
- Identify tight coupling in sample code
- Refactor using constructor injection
- Add @PostConstruct logging

### Lab 309.3 - DTOs
- Create request/response DTOs for User
- Add Bean Validation annotations
- Implement entity-to-DTO conversion

### Lab 309.4 - Service Layer
- Implement UserService with business logic
- Add @Transactional to write operations
- Create PointsService for point management

### Lab 309.5 - REST Controllers
- Build UserController with CRUD endpoints
- Implement RewardController
- Add proper HTTP status codes

### Lab 309.6 - Exception Handling
- Create custom exceptions
- Implement GlobalExceptionHandler
- Test error responses with invalid data

### Lab 309.7 - JWT Security
- Configure Spring Security
- Implement JwtService
- Add role-based access control
- Test with Postman

---

## Module 309 Assessments

### Knowledge-Based Assessment (KBA 309)

1. Explain Spring Boot auto-configuration
2. What is Inversion of Control and why is it important?
3. Why should we use DTOs instead of entities in controllers?
4. What are the responsibilities of the service layer?
5. How does @ControllerAdvice work?
6. Explain the JWT authentication flow
7. When should you use @Transactional?

### Skills-Based Assessment (SBA 309)

Build a complete CRUD API for Orders:
1. Create OrderRequest and OrderResponse DTOs with validation
2. Implement OrderService with business rules
3. Build OrderController with proper endpoints
4. Add exception handling for order errors
5. Secure endpoints (EMPLOYEE can create, ADMIN can approve)
6. Write unit tests for service layer
