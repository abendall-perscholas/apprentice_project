# STORY-031: Create Request and Response DTOs

**Module:** Java EE / Spring Boot (307)  
**Date Range:** 3/23 - 4/3  
**Story Points:** 5

---

## What You're Building

Data Transfer Objects (DTOs) for API requests and responses. DTOs separate the API contract from internal entities, providing security (hiding sensitive fields) and flexibility (API can evolve independently).

---

## Deliverables

| File | Purpose |
|------|---------|
| `dto/auth/LoginRequest.java` | Login credentials |
| `dto/auth/RegisterRequest.java` | Registration data |
| `dto/auth/AuthResponse.java` | Token + user response |
| `dto/user/UserResponse.java` | User data for API |
| `dto/user/PointsAwardRequest.java` | Admin awarding points |
| `dto/reward/RewardRequest.java` | Create/update reward |
| `dto/reward/RewardResponse.java` | Reward data for API |
| `dto/order/OrderRequest.java` | Create order |
| `dto/order/OrderResponse.java` | Order data for API |
| `dto/order/OrderItemResponse.java` | Order item details |
| `dto/points/PointsTransactionResponse.java` | Points history entry |

---

## Why DTOs?

```
Entity (Internal)              DTO (API)
─────────────────              ─────────
User.passwordHash    ───X───>  (never exposed)
User.id              ───────>  UserResponse.id
User.email           ───────>  UserResponse.email
User.first_name      ───────>  UserResponse.firstName  (naming convention)
User.createdAt       ───────>  UserResponse.createdAt  (formatted as ISO string)
```

---

## Acceptance Criteria

```gherkin
Given a user entity is returned
When it's converted to UserResponse
Then passwordHash should NOT be included
And all other fields should be present

Given a login request is received
When validation runs
Then email should be valid format
And password should not be blank

Given a registration request is received
When all fields are valid
Then the user should be created successfully

Given timestamps are serialized
When returned in JSON
Then they should be ISO-8601 format
```

---

## Your Task

### Step 1: Authentication DTOs

**File:** `dto/auth/LoginRequest.java`

```java
package com.company.engagement.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Request body for login endpoint.
 */
public record LoginRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,
    
    @NotBlank(message = "Password is required")
    String password
) {}
```

**File:** `dto/auth/RegisterRequest.java`

```java
package com.company.engagement.dto.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request body for registration endpoint.
 */
public record RegisterRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    String password,
    
    @NotBlank(message = "First name is required")
    @Size(max = 100)
    String firstName,
    
    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    String lastName
) {}
```

**File:** `dto/auth/AuthResponse.java`

```java
package com.company.engagement.dto.auth;

import com.company.engagement.dto.user.UserResponse;

/**
 * Response for login/register with token and user info.
 */
public record AuthResponse(
    String token,
    String tokenType,
    UserResponse user
) {
    public AuthResponse(String token, UserResponse user) {
        this(token, "Bearer", user);
    }
}
```

### Step 2: User DTOs

**File:** `dto/user/UserResponse.java`

```java
package com.company.engagement.dto.user;

import com.company.engagement.entity.User;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * User data returned by API.
 * Note: password is NEVER included.
 */
public record UserResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    String role,
    Integer pointsBalance,
    Boolean isActive,
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    LocalDateTime createdAt
) {
    /**
     * Convert entity to response DTO.
     */
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getRole().name(),
            user.getPointsBalance(),
            user.getIsActive(),
            user.getCreatedAt()
        );
    }
}
```

**File:** `dto/user/PointsAwardRequest.java`

```java
package com.company.engagement.dto.user;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request for admin to award points to a user.
 */
public record PointsAwardRequest(
    @NotNull(message = "Points amount is required")
    @Min(value = 1, message = "Points must be at least 1")
    Integer points,
    
    @NotBlank(message = "Reason is required")
    String reason
) {}
```

### Step 3: Reward DTOs

**File:** `dto/reward/RewardRequest.java`

```java
package com.company.engagement.dto.reward;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Request for creating or updating a reward.
 */
public record RewardRequest(
    @NotBlank(message = "Name is required")
    String name,
    
    String description,
    
    @NotNull(message = "Point cost is required")
    @Min(value = 1, message = "Point cost must be at least 1")
    Integer pointCost,
    
    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    Integer quantity,
    
    String imageUrl,
    
    String category,
    
    Boolean isActive
) {
    // Default isActive to true if not provided
    public RewardRequest {
        if (isActive == null) {
            isActive = true;
        }
    }
}
```

**File:** `dto/reward/RewardResponse.java`

```java
package com.company.engagement.dto.reward;

import com.company.engagement.entity.Reward;

/**
 * Reward data returned by API.
 */
public record RewardResponse(
    Long id,
    String name,
    String description,
    Integer pointCost,
    Integer quantity,
    String imageUrl,
    String category,
    Boolean isActive
) {
    /**
     * Convert entity to response DTO.
     */
    public static RewardResponse from(Reward reward) {
        return new RewardResponse(
            reward.getId(),
            reward.getName(),
            reward.getDescription(),
            reward.getPointCost(),
            reward.getQuantity(),
            reward.getImageUrl(),
            reward.getCategory(),
            reward.getIsActive()
        );
    }
}
```

### Step 4: Order DTOs

**File:** `dto/order/OrderItemRequest.java`

```java
package com.company.engagement.dto.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Single item in an order request.
 */
public record OrderItemRequest(
    @NotNull(message = "Reward ID is required")
    Long rewardId,
    
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    Integer quantity
) {}
```

**File:** `dto/order/OrderRequest.java`

```java
package com.company.engagement.dto.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/**
 * Request for creating a new order.
 */
public record OrderRequest(
    @NotEmpty(message = "Order must have at least one item")
    @Valid
    List<OrderItemRequest> items,
    
    String shippingAddress
) {}
```

**File:** `dto/order/OrderItemResponse.java`

```java
package com.company.engagement.dto.order;

import com.company.engagement.dto.reward.RewardResponse;
import com.company.engagement.entity.OrderItem;

/**
 * Order item with reward details.
 */
public record OrderItemResponse(
    Long id,
    Long rewardId,
    String rewardName,
    Integer quantity,
    Integer pointsEach,
    Integer lineTotal
) {
    public static OrderItemResponse from(OrderItem item) {
        return new OrderItemResponse(
            item.getId(),
            item.getReward().getId(),
            item.getReward().getName(),
            item.getQuantity(),
            item.getPointsEach(),
            item.getLineTotal()
        );
    }
}
```

**File:** `dto/order/OrderResponse.java`

```java
package com.company.engagement.dto.order;

import com.company.engagement.entity.Order;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Order data returned by API.
 */
public record OrderResponse(
    Long id,
    Long userId,
    Integer totalPoints,
    String status,
    String shippingAddress,
    List<OrderItemResponse> items,
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    LocalDateTime createdAt,
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    LocalDateTime updatedAt
) {
    public static OrderResponse from(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
            .map(OrderItemResponse::from)
            .toList();
            
        return new OrderResponse(
            order.getId(),
            order.getUser().getId(),
            order.getTotalPoints(),
            order.getStatus().name(),
            order.getShippingAddress(),
            items,
            order.getCreatedAt(),
            order.getUpdatedAt()
        );
    }
}
```

### Step 5: Points Transaction DTO

**File:** `dto/points/PointsTransactionResponse.java`

```java
package com.company.engagement.dto.points;

import com.company.engagement.entity.PointsLedger;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;

/**
 * Points transaction for history display.
 */
public record PointsTransactionResponse(
    Long id,
    Integer pointsChange,
    String reason,
    String referenceType,
    Long referenceId,
    
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    LocalDateTime createdAt
) {
    public static PointsTransactionResponse from(PointsLedger ledger) {
        return new PointsTransactionResponse(
            ledger.getId(),
            ledger.getPointsChange(),
            ledger.getReason(),
            ledger.getReferenceType() != null ? ledger.getReferenceType().name() : null,
            ledger.getReferenceId(),
            ledger.getCreatedAt()
        );
    }
}
```

---

## How These Map to Frontend Types

| Frontend Type | Backend DTO |
|---------------|-------------|
| `User` | `UserResponse` |
| `Reward` | `RewardResponse` |
| `Order` | `OrderResponse` |
| `OrderItem` | `OrderItemResponse` |
| `PointsTransaction` | `PointsTransactionResponse` |
| `LoginCredentials` | `LoginRequest` |
| `RegisterData` | `RegisterRequest` |

The frontend types from STORY-004 should match these DTOs exactly.

---

## Verification

- [ ] All DTOs compile without errors
- [ ] Validation annotations on request DTOs
- [ ] `from()` factory methods on response DTOs
- [ ] No password/hash fields in response DTOs
- [ ] @JsonFormat on timestamp fields
- [ ] Java records used for immutability

---

## Learning Objectives

After completing this story, you should understand:
- [ ] DTO pattern and why it separates API from entities
- [ ] Java records for immutable data carriers
- [ ] Bean Validation annotations on DTOs
- [ ] Factory methods for entity-to-DTO conversion
- [ ] JSON formatting with Jackson annotations
- [ ] Request vs Response DTO separation
