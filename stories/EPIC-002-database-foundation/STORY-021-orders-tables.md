# STORY-021: Create Orders and Order Items Tables

**Module:** SQL Foundations (304)  
**Date Range:** 3/9 - 3/12  
**Story Points:** 5

---

## What You're Building

The order processing tables: `orders` for redemption requests and `order_items` for the specific rewards in each order. This is a classic one-to-many relationship with foreign keys to both `users` and `rewards`.

---

## Deliverables

| File | Purpose |
|------|---------|
| `backend/src/main/resources/db/V003__create_orders_tables.sql` | Migration for orders + order_items |

---

## The Tables

### Orders Table
```
┌─────────────────────────────────────────────────────────────────────┐
│                           ORDERS TABLE                              │
├──────────────────┬──────────────┬────────────────────────────────────┤
│ Column           │ Type         │ Constraints                        │
├──────────────────┼──────────────┼────────────────────────────────────┤
│ id               │ BIGINT       │ PRIMARY KEY, AUTO_INCREMENT        │
│ user_id          │ BIGINT       │ NOT NULL, FK → users(id)           │
│ total_points     │ INT          │ NOT NULL, CHECK >= 0               │
│ status           │ ENUM         │ NOT NULL, DEFAULT 'PENDING'        │
│ shipping_address │ TEXT         │ NULL (optional)                    │
│ notes            │ TEXT         │ NULL (optional)                    │
│ created_at       │ TIMESTAMP    │ DEFAULT CURRENT_TIMESTAMP          │
│ updated_at       │ TIMESTAMP    │ DEFAULT ... ON UPDATE              │
└──────────────────┴──────────────┴────────────────────────────────────┘

FOREIGN KEYS:
  - user_id → users(id) ON DELETE RESTRICT

INDEXES:
  - idx_orders_user (user_id)
  - idx_orders_status (status)
  - idx_orders_created (created_at)
```

### Order Items Table
```
┌─────────────────────────────────────────────────────────────────────┐
│                        ORDER_ITEMS TABLE                            │
├───────────────┬──────────────┬───────────────────────────────────────┤
│ Column        │ Type         │ Constraints                           │
├───────────────┼──────────────┼───────────────────────────────────────┤
│ id            │ BIGINT       │ PRIMARY KEY, AUTO_INCREMENT           │
│ order_id      │ BIGINT       │ NOT NULL, FK → orders(id)             │
│ reward_id     │ BIGINT       │ NOT NULL, FK → rewards(id)            │
│ quantity      │ INT          │ NOT NULL, DEFAULT 1, CHECK > 0        │
│ points_each   │ INT          │ NOT NULL, CHECK > 0                   │
└───────────────┴──────────────┴───────────────────────────────────────┘

FOREIGN KEYS:
  - order_id → orders(id) ON DELETE CASCADE
  - reward_id → rewards(id) ON DELETE RESTRICT

INDEXES:
  - idx_order_items_order (order_id)
```

---

## Order Status Flow

```
┌─────────┐     ┌──────────┐     ┌─────────┐     ┌───────────┐
│ PENDING │────▶│ APPROVED │────▶│ SHIPPED │────▶│ DELIVERED │
└─────────┘     └──────────┘     └─────────┘     └───────────┘
     │                                                  
     │          ┌───────────┐                           
     └─────────▶│ CANCELLED │                           
                └───────────┘                           
```

---

## Acceptance Criteria

```gherkin
Given I create an order for a user
When I reference a valid user_id
Then the order should be created with status PENDING

Given I try to delete a user
When that user has orders
Then the delete should be blocked (ON DELETE RESTRICT)

Given I delete an order
When the order has order_items
Then all items should be automatically deleted (ON DELETE CASCADE)

Given I try to delete a reward
When that reward is in an order_item
Then the delete should be blocked (ON DELETE RESTRICT)

Given an order with 3 items
When I query with a JOIN
Then I should get all items with their reward details
```

---

## Your Task

### Create the Migration File

**File:** `backend/src/main/resources/db/V003__create_orders_tables.sql`

```sql
-- Migration: V003 - Create Orders and Order Items Tables
-- Author: [Your Name]
-- Date: [Current Date]
-- Description: Creates order processing tables with relationships

-- ============================================
-- ORDERS TABLE
-- ============================================
CREATE TABLE orders (
    -- Primary Key
    -- TODO: id BIGINT AUTO_INCREMENT PRIMARY KEY
    
    -- User Relationship
    -- TODO: user_id BIGINT NOT NULL with FOREIGN KEY to users(id)
    -- Use ON DELETE RESTRICT to prevent deleting users with orders
    
    -- Order Details
    -- TODO: total_points INT NOT NULL with CHECK >= 0
    -- TODO: status ENUM with values: PENDING, APPROVED, SHIPPED, DELIVERED, CANCELLED
    --       Default should be 'PENDING'
    
    -- Optional Fields
    -- TODO: shipping_address TEXT (nullable)
    -- TODO: notes TEXT (nullable)
    
    -- Timestamps
    -- TODO: created_at, updated_at
    
    PRIMARY KEY (id),
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT
);

-- Indexes
-- TODO: Create index on user_id for "my orders" queries
CREATE INDEX idx_orders_user ON orders(user_id);

-- TODO: Create index on status for admin filtering
CREATE INDEX idx_orders_status ON orders(status);

-- TODO: Create index on created_at for date range queries
CREATE INDEX idx_orders_created ON orders(created_at);


-- ============================================
-- ORDER_ITEMS TABLE
-- ============================================
CREATE TABLE order_items (
    -- Primary Key
    -- TODO: id BIGINT AUTO_INCREMENT PRIMARY KEY
    
    -- Relationships
    -- TODO: order_id BIGINT NOT NULL with FK to orders(id)
    --       Use ON DELETE CASCADE (if order deleted, delete items)
    -- TODO: reward_id BIGINT NOT NULL with FK to rewards(id)
    --       Use ON DELETE RESTRICT (can't delete reward that's been ordered)
    
    -- Item Details
    -- TODO: quantity INT NOT NULL DEFAULT 1 with CHECK > 0
    -- TODO: points_each INT NOT NULL with CHECK > 0
    --       (Snapshot of reward price at time of order)
    
    PRIMARY KEY (id),
    
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (reward_id) REFERENCES rewards(id) ON DELETE RESTRICT
);

-- Indexes
-- TODO: Create index on order_id for loading order details
CREATE INDEX idx_order_items_order ON order_items(order_id);
```

---

## Why `points_each` in `order_items`?

This is called **price snapshotting**. We store the point cost at the time of order because:

1. **Prices change** - A reward might cost 500 points today but 750 tomorrow
2. **Historical accuracy** - When viewing old orders, we need the original price
3. **Audit trail** - We can prove what the customer actually paid

```sql
-- Example: Reward price changed after order
-- Original: Headphones = 5000 points
-- New: Headphones = 6000 points

-- Order placed when price was 5000:
SELECT oi.quantity, oi.points_each, r.point_cost as current_price
FROM order_items oi
JOIN rewards r ON oi.reward_id = r.id
WHERE oi.order_id = 1;

-- Result:
-- quantity | points_each | current_price
--    1     |    5000     |     6000
```

---

## Connecting to Frontend Types

```typescript
// frontend/src/types/models.ts
interface Order {
  id: number;
  userId: number;        // → user_id
  totalPoints: number;   // → total_points
  status: OrderStatus;
  shippingAddress?: string;
  items?: OrderItem[];   // Joined from order_items
  createdAt: string;
}

interface OrderItem {
  id: number;
  orderId: number;       // → order_id
  rewardId: number;      // → reward_id
  quantity: number;
  pointsEach: number;    // → points_each
  reward?: Reward;       // Joined from rewards
}

type OrderStatus = 'PENDING' | 'APPROVED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
```

---

## Expected Result After Implementation

```sql
-- Create an order with items
INSERT INTO orders (user_id, total_points, shipping_address)
VALUES (1, 7500, '123 Main St, City, State 12345');

-- Add items to the order
INSERT INTO order_items (order_id, reward_id, quantity, points_each)
VALUES 
    (1, 1, 1, 5000),  -- 1x Headphones @ 5000 pts
    (1, 2, 2, 1250);  -- 2x Gift Cards @ 1250 pts each

-- Query order with items
SELECT 
    o.id as order_id,
    o.status,
    o.total_points,
    oi.quantity,
    r.name as reward_name,
    oi.points_each
FROM orders o
JOIN order_items oi ON o.id = oi.order_id
JOIN rewards r ON oi.reward_id = r.id
WHERE o.id = 1;

-- This should FAIL (can't delete user with orders):
DELETE FROM users WHERE id = 1;

-- Deleting order cascades to items:
DELETE FROM orders WHERE id = 1;
-- order_items rows are automatically deleted
```

---

## Verification

- [ ] Both tables create without errors
- [ ] Foreign key from orders to users works
- [ ] Foreign key from order_items to orders works
- [ ] Foreign key from order_items to rewards works
- [ ] ON DELETE RESTRICT prevents user deletion with orders
- [ ] ON DELETE CASCADE removes items when order deleted
- [ ] ON DELETE RESTRICT prevents reward deletion if ordered
- [ ] Default status is 'PENDING'
- [ ] Indexes are created on all foreign keys

---

## Learning Objectives

After completing this story, you should understand:
- [ ] One-to-many relationships with foreign keys
- [ ] ON DELETE CASCADE vs RESTRICT behavior
- [ ] ENUM types for status workflows
- [ ] Price snapshotting for historical accuracy
- [ ] Index design for JOIN performance
- [ ] Multi-table INSERT sequences
