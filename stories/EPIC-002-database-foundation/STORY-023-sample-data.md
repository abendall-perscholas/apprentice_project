# STORY-023: Create Sample Data Seed Script

**Module:** SQL Foundations (304)  
**Date Range:** 3/9 - 3/12  
**Story Points:** 3

---

## What You're Building

A comprehensive seed script that populates the database with realistic test data. This data will be used for development, testing, and demo purposes. The seed data should match what the frontend is expecting.

---

## Deliverables

| File | Purpose |
|------|---------|
| `backend/src/main/resources/db/V005__seed_data.sql` | Sample data migration |

---

## Seed Data Requirements

| Table | Records | Purpose |
|-------|---------|---------|
| users | 2 admins + 10 employees | Test different roles |
| rewards | 15 items across 5 categories | Catalog variety |
| orders | 10+ in various statuses | Test order workflows |
| order_items | Multiple per order | Test order details |
| points_ledger | Transactions for each user | Test points history |

---

## Sample Users

```
┌─────────────────────────────────────────────────────────────────────┐
│                          ADMIN USERS                                │
├───────────────────────────────┬─────────────────────────────────────┤
│ admin@company.com             │ Admin User (points: 0)              │
│ manager@company.com           │ HR Manager (points: 0)              │
└───────────────────────────────┴─────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                        EMPLOYEE USERS                               │
├───────────────────────────────┬─────────────────────────────────────┤
│ alice@company.com             │ Alice Johnson (points: 3,250)       │
│ bob@company.com               │ Bob Smith (points: 1,500)           │
│ carol@company.com             │ Carol Williams (points: 5,000)      │
│ david@company.com             │ David Brown (points: 750)           │
│ eve@company.com               │ Eve Davis (points: 2,000)           │
│ frank@company.com             │ Frank Miller (points: 0)            │
│ grace@company.com             │ Grace Wilson (points: 4,500)        │
│ henry@company.com             │ Henry Taylor (points: 1,200)        │
│ iris@company.com              │ Iris Anderson (points: 3,000)       │
│ jack@company.com              │ Jack Thomas (points: 800)           │
└───────────────────────────────┴─────────────────────────────────────┘
```

---

## Sample Rewards by Category

```
Electronics (3 items):
  - Wireless Headphones    5,000 pts    qty: 25
  - Portable Charger       1,500 pts    qty: 50
  - Mechanical Keyboard    7,500 pts    qty: 10

Gift Cards (4 items):
  - Amazon $25             2,500 pts    qty: 100
  - Starbucks $10          1,000 pts    qty: 100
  - Target $50             5,000 pts    qty: 50
  - DoorDash $25           2,500 pts    qty: 75

Apparel (3 items):
  - Company T-Shirt        500 pts      qty: 200
  - Company Hoodie         1,500 pts    qty: 100
  - Company Cap            300 pts      qty: 150

Experiences (3 items):
  - Movie Tickets (2)      1,200 pts    qty: 50
  - Spa Day Pass           8,000 pts    qty: 10
  - Escape Room (4)        4,000 pts    qty: 20

Wellness (2 items):
  - Gym Month Pass         3,000 pts    qty: 30
  - Yoga Class Pack        2,000 pts    qty: 40
```

---

## Acceptance Criteria

```gherkin
Given the seed script runs
When I query the users table
Then there should be at least 12 users (2 admin + 10 employee)
And password_hash should not be plaintext

Given the seed data exists
When I query rewards by category
Then each category should have at least 2 items
And all rewards should have quantity > 0

Given seed orders exist
When I query orders by status
Then there should be orders in at least 3 different statuses

Given seed data is loaded
When I check data integrity
Then each user's points_balance should match their ledger sum
```

---

## Your Task

### Create the Seed Data File

**File:** `backend/src/main/resources/db/V005__seed_data.sql`

```sql
-- Migration: V005 - Seed Sample Data
-- Author: [Your Name]
-- Date: [Current Date]
-- Description: Populates database with test data

-- ============================================
-- USERS
-- ============================================
-- Password for all users: "password123" 
-- BCrypt hash: $2a$10$rDkPvvAFV8GgT7B6VnVvUOqQONJ7sX8s6k1N8J0h3GpJr6H2vK9Uy
-- (In production, each user would have a unique password)

INSERT INTO users (email, password_hash, first_name, last_name, role, points_balance) VALUES
-- TODO: Insert 2 admin users
('admin@company.com', '$2a$10$rDkPvvAFV8GgT7B6VnVvUOqQONJ7sX8s6k1N8J0h3GpJr6H2vK9Uy', 
 'Admin', 'User', 'ADMIN', 0),
('manager@company.com', '$2a$10$rDkPvvAFV8GgT7B6VnVvUOqQONJ7sX8s6k1N8J0h3GpJr6H2vK9Uy', 
 'HR', 'Manager', 'ADMIN', 0),

-- TODO: Insert 10 employee users with varying point balances
('alice@company.com', '$2a$10$rDkPvvAFV8GgT7B6VnVvUOqQONJ7sX8s6k1N8J0h3GpJr6H2vK9Uy',
 'Alice', 'Johnson', 'EMPLOYEE', 3250),
-- TODO: Add remaining employees...
;


-- ============================================
-- REWARDS
-- ============================================
-- TODO: Insert 15 rewards across 5 categories

INSERT INTO rewards (name, description, point_cost, quantity, category, image_url) VALUES
-- Electronics
('Wireless Headphones', 'Premium noise-cancelling headphones with 30-hour battery', 
 5000, 25, 'Electronics', '/images/rewards/headphones.jpg'),
-- TODO: Add more electronics...

-- Gift Cards
('Amazon $25 Gift Card', 'Redeemable at Amazon.com', 
 2500, 100, 'Gift Cards', '/images/rewards/amazon.jpg'),
-- TODO: Add more gift cards...

-- Apparel
('Company T-Shirt', 'Comfortable cotton tee with company logo', 
 500, 200, 'Apparel', '/images/rewards/tshirt.jpg'),
-- TODO: Add more apparel...

-- Experiences
('Movie Tickets (2)', 'Two tickets to any standard showing', 
 1200, 50, 'Experiences', '/images/rewards/movie.jpg'),
-- TODO: Add more experiences...

-- Wellness
('Gym Month Pass', 'One month membership at partner gyms', 
 3000, 30, 'Wellness', '/images/rewards/gym.jpg');
-- TODO: Add more wellness...


-- ============================================
-- ORDERS (with various statuses)
-- ============================================
-- TODO: Create orders for different users in different statuses

-- Order 1: Delivered order for Alice
INSERT INTO orders (user_id, total_points, status, shipping_address) VALUES
(3, 5000, 'DELIVERED', '123 Main St, Apt 4B, New York, NY 10001');

INSERT INTO order_items (order_id, reward_id, quantity, points_each) VALUES
(1, 1, 1, 5000);  -- 1x Headphones

-- TODO: Add more orders in PENDING, APPROVED, SHIPPED, CANCELLED statuses


-- ============================================
-- POINTS LEDGER
-- ============================================
-- TODO: Create ledger entries that sum to each user's points_balance

-- Alice's ledger (should sum to 3250)
INSERT INTO points_ledger (user_id, points_change, reason, reference_type, admin_user_id) VALUES
(3, 1000, 'Welcome signup bonus', 'SIGNUP_BONUS', NULL),
(3, 2500, 'Monthly points grant - January', 'MONTHLY_GRANT', 1),
(3, 5000, 'Q4 Excellence Award', 'RECOGNITION', 2),
(3, -5000, 'Order #1 redemption', 'ORDER', NULL),  -- reference_id would be 1
(3, -250, 'Order #X redemption', 'ORDER', NULL);

-- TODO: Add ledger entries for other users
-- Remember: SUM(points_change) should = points_balance for each user


-- ============================================
-- VERIFICATION QUERY
-- ============================================
-- Run this after seeding to verify data integrity:
-- 
-- SELECT 
--     u.email,
--     u.points_balance as stored,
--     COALESCE(SUM(pl.points_change), 0) as calculated
-- FROM users u
-- LEFT JOIN points_ledger pl ON u.id = pl.user_id
-- GROUP BY u.id
-- HAVING u.points_balance != COALESCE(SUM(pl.points_change), 0);
--
-- Should return no rows if data is consistent!
```

---

## Password Note

The BCrypt hash in the seed data corresponds to `password123`. This is:
- **Fine for development/testing**
- **NOT acceptable for production**

The backend will validate passwords using BCrypt's `matches()` function.

---

## Connecting to Frontend Mocks

The seed data should match your frontend mock data from STORY-008. Update the frontend mocks to use the same:
- User emails and names
- Reward names, prices, and categories
- Order statuses

This ensures the frontend and backend are consistent when you wire them together in EPIC-003.

---

## Verification

- [ ] 12 users created (2 admin + 10 employee)
- [ ] 15 rewards created across 5 categories
- [ ] At least 5 orders in different statuses
- [ ] Order items reference valid orders and rewards
- [ ] Ledger entries exist for users with points
- [ ] `SUM(points_change) = points_balance` for all users
- [ ] All foreign key relationships are satisfied

---

## Test Queries

```sql
-- Count users by role
SELECT role, COUNT(*) FROM users GROUP BY role;

-- Count rewards by category
SELECT category, COUNT(*), AVG(point_cost) 
FROM rewards GROUP BY category;

-- Count orders by status
SELECT status, COUNT(*) FROM orders GROUP BY status;

-- Verify points integrity
SELECT u.email, u.points_balance, SUM(pl.points_change) as calculated
FROM users u
LEFT JOIN points_ledger pl ON u.id = pl.user_id
WHERE u.role = 'EMPLOYEE'
GROUP BY u.id;
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Inserting data with foreign key dependencies
- [ ] BCrypt password hashing (hash format, not the algorithm)
- [ ] Data seeding order (parents before children)
- [ ] Verification queries for data integrity
- [ ] Maintaining consistency between frontend and backend data
