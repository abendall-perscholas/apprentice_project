# STORY-018: Design Database Schema and ERD

**Module:** SQL Foundations (304)  
**Date Range:** 3/9 - 3/12  
**Story Points:** 3

---

## What You're Building

A complete Entity-Relationship Diagram (ERD) and normalized database schema for the Employee Engagement Platform. This is the blueprint that defines all tables, columns, data types, and relationships.

---

## Deliverables

| File | Purpose |
|------|---------|
| `backend/src/main/resources/db/schema.sql` | Complete DDL script |
| `docs/database-erd.md` | ERD diagram documentation |

---

## The Data Model

### Entity-Relationship Diagram

```
┌─────────────────────┐
│       USERS         │
├─────────────────────┤
│ PK  id              │
│     email (unique)  │
│     password_hash   │
│     first_name      │
│     last_name       │
│     role            │───────────────────────────┐
│     points_balance  │                           │
│     is_active       │                           │
│     created_at      │                           │
│     updated_at      │                           │
└──────────┬──────────┘                           │
           │                                      │
           │ 1:N                                  │
           ▼                                      │
┌─────────────────────┐                           │
│      ORDERS         │                           │
├─────────────────────┤                           │
│ PK  id              │                           │
│ FK  user_id         │◄──────────────────────────┘
│     total_points    │                    (admin_user_id)
│     status          │
│     shipping_address│
│     notes           │
│     created_at      │
│     updated_at      │
└──────────┬──────────┘
           │
           │ 1:N
           ▼
┌─────────────────────┐         ┌─────────────────────┐
│    ORDER_ITEMS      │         │      REWARDS        │
├─────────────────────┤         ├─────────────────────┤
│ PK  id              │         │ PK  id              │
│ FK  order_id        │────────▶│     name            │
│ FK  reward_id       │         │     description     │
│     quantity        │         │     point_cost      │
│     points_each     │         │     quantity        │
└─────────────────────┘         │     image_url       │
                                │     category        │
                                │     is_active       │
                                │     created_at      │
                                │     updated_at      │
                                └─────────────────────┘

┌─────────────────────┐
│   POINTS_LEDGER     │
├─────────────────────┤
│ PK  id              │
│ FK  user_id         │◄──────── tracks all point transactions
│     points_change   │          (+) for earning, (-) for spending
│     reason          │
│     reference_type  │          'ORDER', 'AWARD', 'SIGNUP_BONUS'
│     reference_id    │          links to order_id if applicable
│ FK  admin_user_id   │          who awarded points (if admin action)
│     created_at      │
└─────────────────────┘
```

---

## Acceptance Criteria

```gherkin
Given I review the schema design
When I check for normalization
Then all tables should be in Third Normal Form (3NF)
And no data should be duplicated across tables
And all relationships should use foreign keys

Given I examine the table relationships
When I trace the foreign keys
Then users should have many orders (1:N)
And orders should have many order_items (1:N)
And order_items should reference rewards (N:1)
And points_ledger should track user transactions (N:1)

Given I review the data types
When I check each column
Then emails should use VARCHAR(255)
And monetary/points values should use INT
And timestamps should use TIMESTAMP with defaults
And text fields should have appropriate lengths
```

---

## Your Task

### Step 1: Create the Schema File

**File:** `backend/src/main/resources/db/schema.sql`

```sql
-- Employee Engagement Platform Database Schema
-- Version: 1.0
-- Database: MySQL 8.x

-- TODO: Drop tables in reverse dependency order (if recreating)
-- This ensures foreign key constraints don't block drops

DROP TABLE IF EXISTS points_ledger;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS rewards;
DROP TABLE IF EXISTS users;

-- ============================================
-- USERS TABLE
-- ============================================
-- TODO: Create the users table with:
-- - Auto-increment primary key
-- - Unique email constraint
-- - Role ENUM (ADMIN, EMPLOYEE)
-- - Default values for points_balance, is_active
-- - Timestamp columns with auto-update

CREATE TABLE users (
    -- TODO: Add columns here
);

-- TODO: Add indexes for frequently queried columns
-- Hint: email is used for login lookups


-- ============================================
-- REWARDS TABLE  
-- ============================================
-- TODO: Create the rewards table with:
-- - Check constraint: point_cost > 0
-- - Check constraint: quantity >= 0
-- - Category for filtering

CREATE TABLE rewards (
    -- TODO: Add columns here
);

-- TODO: Add indexes for filtering


-- ============================================
-- ORDERS TABLE
-- ============================================
-- TODO: Create the orders table with:
-- - Foreign key to users
-- - Status ENUM (PENDING, APPROVED, SHIPPED, DELIVERED, CANCELLED)
-- - ON DELETE RESTRICT (don't allow user deletion if they have orders)

CREATE TABLE orders (
    -- TODO: Add columns here
);

-- TODO: Add indexes for user lookup and status filtering


-- ============================================
-- ORDER_ITEMS TABLE
-- ============================================
-- TODO: Create junction table for orders and rewards
-- - ON DELETE CASCADE for order_id (delete items when order deleted)
-- - ON DELETE RESTRICT for reward_id (don't delete reward with orders)

CREATE TABLE order_items (
    -- TODO: Add columns here
);


-- ============================================
-- POINTS_LEDGER TABLE
-- ============================================
-- TODO: Create audit trail for all point transactions
-- - points_change can be positive (earning) or negative (spending)
-- - reference_type/reference_id link to source of transaction
-- - admin_user_id tracks who made award (nullable for system actions)

CREATE TABLE points_ledger (
    -- TODO: Add columns here
);
```

### Step 2: Create ERD Documentation

**File:** `docs/database-erd.md`

```markdown
# Employee Engagement Platform - Database Design

## Overview

This document describes the database schema for the Employee Engagement Platform.

## Tables Summary

| Table | Purpose | Rows (expected) |
|-------|---------|-----------------|
| users | Employee and admin accounts | 100-10,000 |
| rewards | Catalog of redeemable items | 50-500 |
| orders | Redemption requests | 1,000-100,000 |
| order_items | Items within each order | 2,000-300,000 |
| points_ledger | Point transaction history | 10,000-1,000,000 |

## Relationships

TODO: Document each foreign key relationship and its purpose

## Indexes

TODO: List all indexes and explain why each is needed

## Normalization

This schema follows Third Normal Form (3NF):
- 1NF: All columns contain atomic values
- 2NF: All non-key columns depend on entire primary key
- 3NF: No transitive dependencies

TODO: Explain any denormalization decisions (e.g., points_each in order_items)
```

---

## Normalization Check

Ask yourself these questions:
- **1NF:** Does any column contain multiple values? (e.g., "coffee,tea,soda")
- **2NF:** Does any column depend on only part of a composite key?
- **3NF:** Does any column depend on another non-key column?

### Why `points_each` in `order_items`?
This appears to violate 3NF (we could look up the cost from rewards). However, this is intentional denormalization because:
- Reward prices may change after an order is placed
- We need to preserve the historical price at time of order
- This is a common pattern called "snapshotting"

---

## Verification

- [ ] All 5 tables are defined in schema.sql
- [ ] Primary keys use BIGINT AUTO_INCREMENT
- [ ] Foreign keys are properly defined with ON DELETE actions
- [ ] ENUM types are used for role and status
- [ ] CHECK constraints validate point_cost and quantity
- [ ] Indexes exist for email, user_id, status columns
- [ ] Timestamps have DEFAULT CURRENT_TIMESTAMP
- [ ] ERD documentation explains all relationships

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Entity-Relationship modeling
- [ ] Primary and foreign key relationships
- [ ] Database normalization (1NF, 2NF, 3NF)
- [ ] When and why to denormalize
- [ ] MySQL data types for different use cases
- [ ] Index design for query performance
