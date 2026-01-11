# STORY-020: Create Rewards Table with Categories

**Module:** SQL Foundations (304)  
**Date Range:** 3/9 - 3/12  
**Story Points:** 2

---

## What You're Building

The `rewards` table that stores the catalog of items employees can redeem with their points. This includes product information, pricing in points, inventory tracking, and categorization.

---

## Deliverables

| File | Purpose |
|------|---------|
| `backend/src/main/resources/db/V002__create_rewards_table.sql` | Flyway migration for rewards |

---

## The Rewards Table

```
┌─────────────────────────────────────────────────────────────────────┐
│                           REWARDS TABLE                             │
├───────────────┬──────────────┬───────────────────────────────────────┤
│ Column        │ Type         │ Constraints                           │
├───────────────┼──────────────┼───────────────────────────────────────┤
│ id            │ BIGINT       │ PRIMARY KEY, AUTO_INCREMENT           │
│ name          │ VARCHAR(255) │ NOT NULL                              │
│ description   │ TEXT         │ NULL (optional)                       │
│ point_cost    │ INT          │ NOT NULL, CHECK > 0                   │
│ quantity      │ INT          │ NOT NULL, DEFAULT 0, CHECK >= 0       │
│ image_url     │ VARCHAR(500) │ NULL (optional)                       │
│ category      │ VARCHAR(100) │ NULL (for filtering)                  │
│ is_active     │ BOOLEAN      │ NOT NULL, DEFAULT TRUE                │
│ created_at    │ TIMESTAMP    │ DEFAULT CURRENT_TIMESTAMP             │
│ updated_at    │ TIMESTAMP    │ DEFAULT ... ON UPDATE                 │
└───────────────┴──────────────┴───────────────────────────────────────┘

INDEXES:
  - idx_rewards_active (is_active) - for filtering active rewards
  - idx_rewards_category (category) - for category filtering
```

---

## Acceptance Criteria

```gherkin
Given I insert a new reward
When I set point_cost to 0 or negative
Then the insert should fail due to CHECK constraint

Given I insert a new reward
When I don't provide a quantity
Then it should default to 0

Given I query for available rewards
When I filter by is_active = TRUE AND quantity > 0
Then only purchasable rewards should be returned

Given rewards have categories
When I query by category = 'Electronics'
Then the query should use the idx_rewards_category index
```

---

## Your Task

### Create the Migration File

**File:** `backend/src/main/resources/db/V002__create_rewards_table.sql`

```sql
-- Migration: V002 - Create Rewards Table
-- Author: [Your Name]
-- Date: [Current Date]
-- Description: Creates the rewards catalog table

CREATE TABLE rewards (
    -- Primary Key
    -- TODO: Define id as BIGINT with AUTO_INCREMENT
    
    -- Product Information
    -- TODO: name VARCHAR(255) NOT NULL
    -- TODO: description TEXT (can be NULL for optional long description)
    
    -- Pricing & Inventory
    -- TODO: point_cost INT NOT NULL with CHECK > 0
    -- TODO: quantity INT NOT NULL DEFAULT 0 with CHECK >= 0
    
    -- Display
    -- TODO: image_url VARCHAR(500) (can be NULL)
    -- TODO: category VARCHAR(100) (can be NULL, for filtering)
    
    -- Status
    -- TODO: is_active BOOLEAN NOT NULL DEFAULT TRUE
    
    -- Timestamps
    -- TODO: created_at with DEFAULT CURRENT_TIMESTAMP
    -- TODO: updated_at with DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    
    PRIMARY KEY (id)
);

-- Indexes for Performance
-- TODO: Index for filtering active rewards
CREATE INDEX idx_rewards_active ON rewards(is_active);

-- TODO: Index for category filtering
CREATE INDEX idx_rewards_category ON rewards(category);
```

---

## Sample Categories

The platform should support these reward categories:

| Category | Examples |
|----------|----------|
| Electronics | Headphones, Chargers, Keyboards |
| Gift Cards | Amazon, Starbucks, Target |
| Apparel | Company swag, T-shirts, Hoodies |
| Experiences | Movie tickets, Concert passes |
| Home & Office | Desk accessories, Plants |
| Wellness | Gym membership, Massage |

---

## Connecting to Frontend Types

Compare your table to the TypeScript type from STORY-004:

```typescript
// frontend/src/types/models.ts
interface Reward {
  id: number;
  name: string;
  description?: string;  // → description (nullable TEXT)
  pointCost: number;     // → point_cost
  quantity: number;
  imageUrl?: string;     // → image_url
  category?: string;
  isActive: boolean;     // → is_active
}
```

---

## Expected Result After Implementation

```sql
-- Insert a reward
INSERT INTO rewards (name, description, point_cost, quantity, category, image_url)
VALUES (
    'Wireless Headphones',
    'Premium noise-cancelling headphones with 30-hour battery life',
    5000,
    25,
    'Electronics',
    '/images/headphones.jpg'
);

-- This should FAIL (point_cost must be positive):
INSERT INTO rewards (name, point_cost) VALUES ('Free Item', 0);

-- This should FAIL (quantity can't be negative):
INSERT INTO rewards (name, point_cost, quantity) VALUES ('Test', 100, -5);

-- Query active, in-stock rewards by category
SELECT * FROM rewards 
WHERE is_active = TRUE 
  AND quantity > 0 
  AND category = 'Electronics'
ORDER BY point_cost ASC;
```

---

## Verification

- [ ] Table creates without errors
- [ ] CHECK constraint prevents point_cost <= 0
- [ ] CHECK constraint prevents quantity < 0
- [ ] Default quantity is 0
- [ ] Default is_active is TRUE
- [ ] Indexes are created for is_active and category
- [ ] NULL is allowed for description, image_url, category

---

## Test Your Work

```sql
-- Verify table structure
DESCRIBE rewards;

-- Verify indexes
SHOW INDEXES FROM rewards;

-- Test constraint violations
INSERT INTO rewards (name, point_cost) VALUES ('Zero Cost', 0);
-- Should fail: CHECK constraint violated

UPDATE rewards SET quantity = -1 WHERE id = 1;
-- Should fail: CHECK constraint violated
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] TEXT vs VARCHAR for long content
- [ ] CHECK constraints for business rules
- [ ] Index design for common query patterns
- [ ] Nullable vs NOT NULL column design
- [ ] Default values for inventory management
