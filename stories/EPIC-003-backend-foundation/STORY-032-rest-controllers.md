# STORY-032: Create REST API Controllers

**Module:** Web Services and Microservices (309)  
**Date Range:** 4/6 - 4/7  
**Story Points:** 8

---

## What You're Building

The REST controllers that expose the API endpoints. These handle HTTP requests, validate input, call services, and return responses. This is where the frontend finally connects to the backend!

---

## Deliverables

| File | Purpose |
|------|---------|
| `controller/AuthController.java` | Login, register, current user |
| `controller/RewardController.java` | Reward catalog endpoints |
| `controller/OrderController.java` | Order management |
| `controller/UserController.java` | User profile and admin user management |
| `controller/AdminController.java` | Admin-only operations |

---

## API Endpoints

```
Public Endpoints (no auth required):
  POST /api/auth/login          - Login
  POST /api/auth/register       - Register new user
  GET  /api/rewards             - List available rewards
  GET  /api/rewards/:id         - Get reward details

Protected Endpoints (auth required):
  GET  /api/auth/me             - Get current user
  GET  /api/users/me            - Get profile with points history
  PUT  /api/users/me            - Update profile
  GET  /api/orders              - Get my orders
  POST /api/orders              - Create new order
  GET  /api/orders/:id          - Get order details

Admin Endpoints (admin role required):
  GET  /api/admin/users         - List all users
  PUT  /api/admin/users/:id/points - Award points
  POST /api/admin/rewards       - Create reward
  PUT  /api/admin/rewards/:id   - Update reward
  DELETE /api/admin/rewards/:id - Delete reward
  GET  /api/admin/orders        - List all orders
  PUT  /api/admin/orders/:id/status - Update order status
```

---

## Acceptance Criteria

```gherkin
Given the API is running
When I call GET /api/rewards
Then I should receive a list of available rewards as JSON

Given I have valid credentials
When I call POST /api/auth/login
Then I should receive a JWT token and user info

Given I am authenticated
When I call POST /api/orders with a valid cart
Then an order should be created
And my points should be deducted
And I should receive the order details

Given I am an admin
When I call PUT /api/admin/users/5/points
Then the user should receive points
And a ledger entry should be created
```

---

## Your Task

### Step 1: Create AuthController

**File:** `controller/AuthController.java`

```java
package com.company.engagement.controller;

import com.company.engagement.dto.auth.AuthResponse;
import com.company.engagement.dto.auth.LoginRequest;
import com.company.engagement.dto.auth.RegisterRequest;
import com.company.engagement.dto.user.UserResponse;
import com.company.engagement.entity.User;
import com.company.engagement.service.UserService;
import com.company.engagement.security.JwtTokenProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthController(AuthenticationManager authenticationManager,
                          UserService userService,
                          JwtTokenProvider jwtTokenProvider) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * POST /api/auth/login
     * Authenticate user and return JWT token.
     */
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        // TODO: Authenticate with Spring Security
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        // TODO: Generate JWT token
        String token = jwtTokenProvider.generateToken(authentication);

        // TODO: Get user and return response
        User user = userService.findByEmail(request.email());
        UserResponse userResponse = UserResponse.from(user);

        return ResponseEntity.ok(new AuthResponse(token, userResponse));
    }

    /**
     * POST /api/auth/register
     * Register a new user.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        // TODO: Create user via service
        User user = userService.registerUser(
            request.email(),
            request.password(),
            request.firstName(),
            request.lastName()
        );

        // TODO: Generate token for immediate login
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        String token = jwtTokenProvider.generateToken(authentication);

        UserResponse userResponse = UserResponse.from(user);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new AuthResponse(token, userResponse));
    }

    /**
     * GET /api/auth/me
     * Get current authenticated user.
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByEmail(userDetails.getUsername());
        return ResponseEntity.ok(UserResponse.from(user));
    }
}
```

### Step 2: Create RewardController

**File:** `controller/RewardController.java`

```java
package com.company.engagement.controller;

import com.company.engagement.dto.reward.RewardResponse;
import com.company.engagement.entity.Reward;
import com.company.engagement.service.RewardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    /**
     * GET /api/rewards
     * List all available rewards (active and in stock).
     */
    @GetMapping
    public ResponseEntity<List<RewardResponse>> getRewards(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Integer maxPoints) {
        
        List<Reward> rewards;
        
        // TODO: Apply filters
        if (search != null && !search.isBlank()) {
            rewards = rewardService.search(search);
        } else if (category != null && !category.isBlank()) {
            rewards = rewardService.findByCategory(category);
        } else if (maxPoints != null) {
            rewards = rewardService.findAffordable(maxPoints);
        } else {
            rewards = rewardService.findAvailableRewards();
        }

        List<RewardResponse> response = rewards.stream()
            .map(RewardResponse::from)
            .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/rewards/categories
     * Get list of available categories.
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(rewardService.findAllCategories());
    }

    /**
     * GET /api/rewards/{id}
     * Get reward details.
     */
    @GetMapping("/{id}")
    public ResponseEntity<RewardResponse> getReward(@PathVariable Long id) {
        Reward reward = rewardService.findById(id);
        return ResponseEntity.ok(RewardResponse.from(reward));
    }
}
```

### Step 3: Create OrderController

**File:** `controller/OrderController.java`

```java
package com.company.engagement.controller;

import com.company.engagement.dto.order.OrderRequest;
import com.company.engagement.dto.order.OrderResponse;
import com.company.engagement.entity.Order;
import com.company.engagement.entity.User;
import com.company.engagement.service.OrderService;
import com.company.engagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    /**
     * GET /api/orders
     * Get current user's orders.
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByEmail(userDetails.getUsername());
        List<Order> orders = orderService.findByUser(user.getId());

        List<OrderResponse> response = orders.stream()
            .map(OrderResponse::from)
            .toList();

        return ResponseEntity.ok(response);
    }

    /**
     * GET /api/orders/{id}
     * Get order details.
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByEmail(userDetails.getUsername());
        Order order = orderService.findById(id);

        // TODO: Verify user owns this order (or is admin)
        if (!order.getUser().getId().equals(user.getId())) {
            // Admins can view any order - check role
            // For now, return forbidden
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(OrderResponse.from(order));
    }

    /**
     * POST /api/orders
     * Create a new order from cart.
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByEmail(userDetails.getUsername());

        // TODO: Convert request items to Map<rewardId, quantity>
        Map<Long, Integer> items = request.items().stream()
            .collect(Collectors.toMap(
                item -> item.rewardId(),
                item -> item.quantity(),
                Integer::sum  // Handle duplicate reward IDs by summing quantities
            ));

        Order order = orderService.createOrder(user, items, request.shippingAddress());

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(OrderResponse.from(order));
    }
}
```

### Step 4: Create AdminController

**File:** `controller/AdminController.java`

```java
package com.company.engagement.controller;

import com.company.engagement.dto.order.OrderResponse;
import com.company.engagement.dto.reward.RewardRequest;
import com.company.engagement.dto.reward.RewardResponse;
import com.company.engagement.dto.user.PointsAwardRequest;
import com.company.engagement.dto.user.UserResponse;
import com.company.engagement.entity.*;
import com.company.engagement.service.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")  // All endpoints require ADMIN role
public class AdminController {

    private final UserService userService;
    private final RewardService rewardService;
    private final OrderService orderService;
    private final PointsService pointsService;

    public AdminController(UserService userService,
                           RewardService rewardService,
                           OrderService orderService,
                           PointsService pointsService) {
        this.userService = userService;
        this.rewardService = rewardService;
        this.orderService = orderService;
        this.pointsService = pointsService;
    }

    // ==================== USER MANAGEMENT ====================

    /**
     * GET /api/admin/users
     * List all users.
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<User> users = userService.findAll();
        return ResponseEntity.ok(users.stream().map(UserResponse::from).toList());
    }

    /**
     * PUT /api/admin/users/{id}/points
     * Award points to a user.
     */
    @PutMapping("/users/{id}/points")
    public ResponseEntity<UserResponse> awardPoints(
            @PathVariable Long id,
            @Valid @RequestBody PointsAwardRequest request,
            @AuthenticationPrincipal UserDetails adminDetails) {
        
        User user = userService.findById(id);
        User admin = userService.findByEmail(adminDetails.getUsername());

        pointsService.awardPoints(user, request.points(), request.reason(), admin);

        // Refresh user to get updated balance
        user = userService.findById(id);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    /**
     * PUT /api/admin/users/{id}/status
     * Activate or deactivate a user.
     */
    @PutMapping("/users/{id}/status")
    public ResponseEntity<UserResponse> setUserStatus(
            @PathVariable Long id,
            @RequestParam boolean active) {
        
        User user = userService.setActive(id, active);
        return ResponseEntity.ok(UserResponse.from(user));
    }

    // ==================== REWARD MANAGEMENT ====================

    /**
     * GET /api/admin/rewards
     * List all rewards (including inactive).
     */
    @GetMapping("/rewards")
    public ResponseEntity<List<RewardResponse>> getAllRewards() {
        List<Reward> rewards = rewardService.findAll();
        return ResponseEntity.ok(rewards.stream().map(RewardResponse::from).toList());
    }

    /**
     * POST /api/admin/rewards
     * Create a new reward.
     */
    @PostMapping("/rewards")
    public ResponseEntity<RewardResponse> createReward(
            @Valid @RequestBody RewardRequest request) {
        
        Reward reward = new Reward(
            request.name(),
            request.description(),
            request.pointCost(),
            request.quantity(),
            request.category()
        );
        reward.setImageUrl(request.imageUrl());
        reward.setIsActive(request.isActive());

        Reward saved = rewardService.create(reward);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(RewardResponse.from(saved));
    }

    /**
     * PUT /api/admin/rewards/{id}
     * Update a reward.
     */
    @PutMapping("/rewards/{id}")
    public ResponseEntity<RewardResponse> updateReward(
            @PathVariable Long id,
            @Valid @RequestBody RewardRequest request) {
        
        Reward updates = new Reward(
            request.name(),
            request.description(),
            request.pointCost(),
            request.quantity(),
            request.category()
        );
        updates.setImageUrl(request.imageUrl());
        updates.setIsActive(request.isActive());

        Reward updated = rewardService.update(id, updates);
        return ResponseEntity.ok(RewardResponse.from(updated));
    }

    /**
     * DELETE /api/admin/rewards/{id}
     * Soft delete (deactivate) a reward.
     */
    @DeleteMapping("/rewards/{id}")
    public ResponseEntity<Void> deleteReward(@PathVariable Long id) {
        rewardService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    // ==================== ORDER MANAGEMENT ====================

    /**
     * GET /api/admin/orders
     * List all orders.
     */
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders(
            @RequestParam(required = false) String status) {
        
        List<Order> orders;
        if (status != null && !status.isBlank()) {
            OrderStatus orderStatus = OrderStatus.valueOf(status.toUpperCase());
            orders = orderService.findByStatus(orderStatus);
        } else {
            orders = orderService.findAll();
        }

        return ResponseEntity.ok(orders.stream().map(OrderResponse::from).toList());
    }

    /**
     * PUT /api/admin/orders/{id}/status
     * Update order status.
     */
    @PutMapping("/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        
        OrderStatus newStatus = OrderStatus.valueOf(status.toUpperCase());
        Order order = orderService.updateStatus(id, newStatus);
        return ResponseEntity.ok(OrderResponse.from(order));
    }
}
```

---

## Wiring Frontend to Backend

Now that the backend is complete, update your frontend to use real API calls:

### 1. Update API Base URL

**File:** `frontend/.env`

```
VITE_API_URL=http://localhost:8080/api
```

### 2. Remove Mock Data

**File:** `frontend/src/services/api.ts`

Remove or comment out all mock responses. The actual fetch calls should work now.

### 3. Test the Connection

```bash
# Terminal 1: Start backend
cd backend
mvn spring-boot:run

# Terminal 2: Start frontend
cd frontend
npm run dev
```

---

## Verification

- [ ] All 5 controllers compile
- [ ] @RestController and @RequestMapping on each
- [ ] @Valid on request body parameters
- [ ] @AuthenticationPrincipal to get current user
- [ ] @PreAuthorize for admin endpoints
- [ ] Proper HTTP status codes (200, 201, 204, 400, 401, 403, 404)
- [ ] Frontend can login and fetch rewards

---

## Learning Objectives

After completing this story, you should understand:
- [ ] @RestController vs @Controller
- [ ] Request mapping annotations (@GetMapping, @PostMapping, etc.)
- [ ] @RequestBody and @PathVariable binding
- [ ] @Valid for request validation
- [ ] @AuthenticationPrincipal for accessing current user
- [ ] @PreAuthorize for method-level security
- [ ] ResponseEntity for controlling HTTP responses
