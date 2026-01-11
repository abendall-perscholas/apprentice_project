# STORY-022: Create Points Ledger for Audit Trail

**Module:** SQL Foundations (304)  
**Date Range:** 3/9 - 3/12  
**Story Points:** 3

---

## What You're Building

The `points_ledger` table that tracks every point transaction - earning and spending. This provides a complete audit trail so you can always explain how a user's balance got to its current value.

---

## Deliverables

| File | Purpose |
|------|---------|
| `backend/src/main/resources/db/V004__create_points_ledger.sql` | Migration for points ledger |

---

## The Points Ledger Table

```
┌─────────────────────────────────────────────────────────────────────┐
│                       POINTS_LEDGER TABLE                           │
├────────────────┬──────────────┬──────────────────────────────────────┤
│ Column         │ Type         │ Constraints                          │
├────────────────┼──────────────┼──────────────────────────────────────┤
│ id             │ BIGINT       │ PRIMARY KEY, AUTO_INCREMENT          │
│ user_id        │ BIGINT       │ NOT NULL, FK → users(id)             │
│ points_change  │ INT          │ NOT NULL (positive or negative)      │
│ reason         │ VARCHAR(255) │ NOT NULL                             │
│ reference_type │ VARCHAR(50)  │ NULL ('ORDER', 'AWARD', etc.)        │
│ reference_id   │ BIGINT       │ NULL (links to order_id, etc.)       │
│ admin_user_id  │ BIGINT       │ NULL, FK → users(id)                 │
│ created_at     │ TIMESTAMP    │ DEFAULT CURRENT_TIMESTAMP            │
└────────────────┴──────────────┴──────────────────────────────────────┘

FOREIGN KEYS:
  - user_id → users(id) ON DELETE RESTRICT
  - admin_user_id → users(id) ON DELETE SET NULL

INDEXES:
  - idx_ledger_user (user_id)
  - idx_ledger_created (created_at)
  - idx_ledger_reference (reference_type, reference_id)
```

---

## How the Ledger Works

```
┌─────────────────────────────────────────────────────────────────────┐
│ User: alice@company.com                                             │
│ Current Balance: 3,250 points                                       │
├─────────────────────────────────────────────────────────────────────┤
│ Date       │ Change  │ Reason                   │ Running Balance   │
├────────────┼─────────┼──────────────────────────┼───────────────────┤
│ Jan 1      │ +1000   │ Welcome bonus            │ 1,000             │
│ Jan 15     │ +500    │ Q4 Performance Award     │ 1,500             │
│ Feb 1      │ +2500   │ Monthly points grant     │ 4,000             │
│ Feb 10     │ -750    │ Order #42 redemption     │ 3,250             │
└────────────┴─────────┴──────────────────────────┴───────────────────┘

SUM of all points_change = 1000 + 500 + 2500 - 750 = 3,250 ✓
```

---

## Acceptance Criteria

```gherkin
Given points are awarded to an employee
When I insert a ledger entry
Then points_change should be positive
And reason should describe the award
And admin_user_id should track who granted points

Given points are spent on an order
When I insert a ledger entry
Then points_change should be negative
And reference_type should be 'ORDER'
And reference_id should be the order's id

Given a user has transaction history
When I calculate SUM(points_change) for that user
Then it should equal their points_balance in the users table

Given I need to reverse an order
When the order is cancelled
Then a positive ledger entry should refund the points
And the reason should reference the cancellation
```

---

## Your Task

### Create the Migration File

**File:** `backend/src/main/resources/db/V004__create_points_ledger.sql`

```sql
-- Migration: V004 - Create Points Ledger Table
-- Author: [Your Name]
-- Date: [Current Date]
-- Description: Creates audit trail for all point transactions

CREATE TABLE points_ledger (
    -- Primary Key
    -- TODO: id BIGINT AUTO_INCREMENT PRIMARY KEY
    
    -- User receiving points
    -- TODO: user_id BIGINT NOT NULL with FK to users(id)
    -- Use ON DELETE RESTRICT (can't delete user with transaction history)
    
    -- Transaction Details
    -- TODO: points_change INT NOT NULL (can be positive or negative)
    -- TODO: reason VARCHAR(255) NOT NULL (human-readable description)
    
    -- Reference to source (optional)
    -- TODO: reference_type VARCHAR(50) (e.g., 'ORDER', 'AWARD', 'SIGNUP_BONUS')
    -- TODO: reference_id BIGINT (e.g., order_id if reference_type = 'ORDER')
    
    -- Admin who made the change (for manual awards)
    -- TODO: admin_user_id BIGINT with FK to users(id)
    -- Use ON DELETE SET NULL (if admin deleted, keep the record)
    
    -- Timestamp (no updated_at - ledger entries are immutable)
    -- TODO: created_at with DEFAULT CURRENT_TIMESTAMP
    
    PRIMARY KEY (id),
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (admin_user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Indexes
-- TODO: Create index on user_id for "my transactions" queries
CREATE INDEX idx_ledger_user ON points_ledger(user_id);

-- TODO: Create index on created_at for date range queries
CREATE INDEX idx_ledger_created ON points_ledger(created_at);

-- TODO: Create composite index for reference lookups
CREATE INDEX idx_ledger_reference ON points_ledger(reference_type, reference_id);
```

---

## Reference Types

| reference_type | Description | reference_id points to |
|----------------|-------------|------------------------|
| `ORDER` | Points spent on redemption | orders.id |
| `ORDER_CANCEL` | Points refunded from cancellation | orders.id |
| `SIGNUP_BONUS` | New account bonus | NULL |
| `MONTHLY_GRANT` | Recurring points allocation | NULL |
| `RECOGNITION` | Manager recognition award | NULL |
| `ADJUSTMENT` | Manual correction | NULL |

---

## Data Integrity Rule

The sum of ledger entries should always equal the user's balance:

```sql
-- This query should return no results if data is consistent
SELECT 
    u.id,
    u.email,
    u.points_balance as stored_balance,
    COALESCE(SUM(pl.points_change), 0) as calculated_balance
FROM users u
LEFT JOIN points_ledger pl ON u.id = pl.user_id
GROUP BY u.id
HAVING u.points_balance != COALESCE(SUM(pl.points_change), 0);
```

---

## Expected Result After Implementation

```sql
-- Award signup bonus (system action, no admin)
INSERT INTO points_ledger (user_id, points_change, reason, reference_type)
VALUES (1, 1000, 'Welcome signup bonus', 'SIGNUP_BONUS');

-- Admin awards recognition points
INSERT INTO points_ledger (user_id, points_change, reason, reference_type, admin_user_id)
VALUES (1, 500, 'Q4 Excellence Award', 'RECOGNITION', 2);

-- User places order (spending points)
INSERT INTO points_ledger (user_id, points_change, reason, reference_type, reference_id)
VALUES (1, -750, 'Order #42 redemption', 'ORDER', 42);

-- Order cancelled (refund)
INSERT INTO points_ledger (user_id, points_change, reason, reference_type, reference_id)
VALUES (1, 750, 'Order #42 cancelled - refund', 'ORDER_CANCEL', 42);

-- View user's transaction history
SELECT 
    pl.created_at,
    pl.points_change,
    pl.reason,
    pl.reference_type,
    CONCAT(admin.first_name, ' ', admin.last_name) as awarded_by
FROM points_ledger pl
LEFT JOIN users admin ON pl.admin_user_id = admin.id
WHERE pl.user_id = 1
ORDER BY pl.created_at DESC;
```

---

## Connecting to Frontend

This data appears in the Profile page's points history section:

```typescript
// What the API returns
interface PointsTransaction {
  id: number;
  pointsChange: number;
  reason: string;
  createdAt: string;
}

// Profile page displays:
// ┌─────────────────────────────────────────────────┐
// │ Points History                                  │
// ├─────────────────────────────────────────────────┤
// │ +1000  Welcome signup bonus          Jan 1      │
// │ +500   Q4 Excellence Award           Jan 15     │
// │ -750   Order #42 redemption          Feb 10     │
// └─────────────────────────────────────────────────┘
```

---

## Verification

- [ ] Table creates without errors
- [ ] Foreign key to users(id) works
- [ ] Foreign key to admin_user_id works with ON DELETE SET NULL
- [ ] points_change accepts both positive and negative values
- [ ] Indexes are created for user_id, created_at, and reference lookup
- [ ] Ledger entries are immutable (no updated_at column)

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Audit trail design patterns
- [ ] Self-referencing foreign keys (user table referenced twice)
- [ ] ON DELETE SET NULL vs RESTRICT
- [ ] Composite indexes for multi-column lookups
- [ ] Data integrity through ledger reconciliation
- [ ] Immutable records (append-only tables)
