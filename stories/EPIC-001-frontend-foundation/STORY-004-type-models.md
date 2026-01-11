# STORY-004: Create TypeScript Type Models

**Module:** JavaScript Fundamentals (308) + TypeScript (317)  
**Date Range:** 1/21 - 1/26  
**Story Points:** 2

---

## What You're Building

TypeScript interfaces that define the shape of all data in the application. These types ensure you're working with data correctly and catch errors at compile time.

---

## Deliverables

| File | Purpose |
|------|---------|
| `types/models.ts` | Core domain models (User, Reward, Order, etc.) |
| `types/api.ts` | API request/response types |
| `types/index.ts` | Barrel export |

---

## The Data Model

This is the data you'll work with throughout the platform:

```
User
├── id, email, firstName, lastName
├── role (ADMIN or EMPLOYEE)
├── pointsBalance
└── isActive

Reward
├── id, name, description
├── pointCost, quantity
├── category, imageUrl
└── isActive

Order
├── id, userId
├── status (PENDING, APPROVED, SHIPPED, DELIVERED, CANCELLED)
├── totalPoints
├── items[] → OrderItem
└── createdAt

OrderItem
├── id, rewardId
├── quantity, pointsEach
└── reward (reference)

CartItem (frontend only)
├── reward (reference)
└── quantity
```

---

## Acceptance Criteria

```gherkin
Given I create a User object
When I omit required fields
Then TypeScript should show an error

Given I create a Reward object
When I set pointCost to a string
Then TypeScript should show an error

Given I have a CartItem
When I try to access item.reward.name
Then TypeScript should know the correct type
And provide autocomplete
```

---

## Your Task

### Step 1: Create Core Models

**File:** `types/models.ts`

```typescript
/**
 * User roles in the system
 */
export type Role = 'ADMIN' | 'EMPLOYEE';

/**
 * Order status progression:
 * PENDING → APPROVED → SHIPPED → DELIVERED
 *       ↘ CANCELLED ↙
 */
export type OrderStatus = 'PENDING' | 'APPROVED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';

/**
 * User account in the system
 */
export interface User {
  // TODO: Define all user properties
  // id: number
  // email: string
  // firstName: string
  // lastName: string
  // role: Role
  // pointsBalance: number
  // isActive: boolean
  // createdAt?: string (optional - may not always be included)
}

/**
 * A reward item that employees can redeem
 */
export interface Reward {
  // TODO: Define all reward properties
  // id: number
  // name: string
  // description: string
  // pointCost: number
  // quantity: number (inventory count)
  // imageUrl: string
  // category: string
  // isActive: boolean
}

/**
 * A line item in an order
 */
export interface OrderItem {
  // TODO: Define order item properties
  // id: number
  // rewardId: number
  // quantity: number
  // pointsEach: number (points at time of purchase)
  // reward?: Reward (optional - included when fetching order details)
}

/**
 * An order placed by a user
 */
export interface Order {
  // TODO: Define order properties
  // id: number
  // userId: number
  // status: OrderStatus
  // totalPoints: number
  // items: OrderItem[]
  // shippingAddress?: string
  // notes?: string
  // createdAt: string
  // updatedAt?: string
}

/**
 * A ledger entry tracking points earned or spent
 */
export interface PointsLedger {
  // TODO: Define ledger entry properties
  // id: number
  // userId: number
  // pointsChange: number (positive = earned, negative = spent)
  // reason: string
  // referenceType?: string (e.g., "ORDER", "AWARD")
  // referenceId?: number
  // createdAt: string
}

/**
 * Cart item (frontend-only, not persisted to backend)
 */
export interface CartItem {
  reward: Reward;
  quantity: number;
}

/**
 * Cart state
 */
export interface Cart {
  items: CartItem[];
  totalPoints: number;
  itemCount: number;
}
```

### Step 2: Create API Types

**File:** `types/api.ts`

```typescript
import { User, Reward, Order, OrderItem } from './models';

/**
 * Standard API response wrapper
 */
export interface ApiResponse<T> {
  // TODO: Define API response shape
  // data: T
  // message?: string
  // timestamp: string
}

/**
 * Paginated response for list endpoints
 */
export interface PaginatedResponse<T> {
  // TODO: Define pagination shape
  // content: T[]
  // page: number
  // size: number
  // totalElements: number
  // totalPages: number
}

/**
 * Login request body
 */
export interface LoginRequest {
  email: string;
  password: string;
}

/**
 * Login response
 */
export interface LoginResponse {
  // TODO: What comes back from login?
  // token: string
  // user: User
}

/**
 * Register request body
 */
export interface RegisterRequest {
  // TODO: What's needed to register?
  // email: string
  // password: string
  // firstName: string
  // lastName: string
}

/**
 * Create order request
 */
export interface CreateOrderRequest {
  // TODO: What's needed to create an order?
  // items: { rewardId: number; quantity: number }[]
  // shippingAddress?: string
  // notes?: string
}

/**
 * Award points request (admin only)
 */
export interface AwardPointsRequest {
  // TODO: What's needed to award points?
  // userId: number
  // points: number
  // reason: string
}

/**
 * API Error response
 */
export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
}
```

### Step 3: Create Barrel Export

**File:** `types/index.ts`

```typescript
export * from './models';
export * from './api';
```

---

## Using Your Types

Once created, use these types throughout your code:

```typescript
// In a component
import { User, Reward, CartItem } from '@/types';

function RewardCard({ reward }: { reward: Reward }) {
  // TypeScript knows reward.name, reward.pointCost, etc.
}

// In a service
async function login(email: string, password: string): Promise<LoginResponse> {
  // TypeScript enforces return type
}
```

---

## Verification

Your types are correct if:
- [ ] No TypeScript errors in `types/` folder
- [ ] You can import types in other files
- [ ] IDE autocomplete works when using the types
- [ ] Assigning wrong types shows errors

---

## Learning Objectives

After completing this story, you should understand:
- [ ] TypeScript interfaces vs types
- [ ] Union types (`'A' | 'B'`)
- [ ] Optional properties (`property?: type`)
- [ ] Generic types (`ApiResponse<T>`)
- [ ] How types flow through your application
