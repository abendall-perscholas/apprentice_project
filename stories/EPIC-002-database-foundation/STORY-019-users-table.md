# STORY-019: Create Users Table with Constraints

**Module:** SQL Foundations (304)  
**Date Range:** 3/9 - 3/12  
**Story Points:** 3

---

## What You're Building

The `users` table that stores employee and administrator accounts. This table includes authentication fields, role management, and the points balance that employees accumulate.

---

## Deliverables

| File | Purpose |
|------|---------|
| `backend/src/main/resources/db/V001__create_users_table.sql` | Flyway migration for users |

---

## The Users Table

```
┌─────────────────────────────────────────────────────────────────────┐
│                            USERS TABLE                              │
├───────────────┬──────────────┬───────────────────────────────────────┤
│ Column        │ Type         │ Constraints                           │
├───────────────┼──────────────┼───────────────────────────────────────┤
│ id            │ BIGINT       │ PRIMARY KEY, AUTO_INCREMENT           │
│ email         │ VARCHAR(255) │ NOT NULL, UNIQUE                      │
│ password_hash │ VARCHAR(255) │ NOT NULL                              │
│ first_name    │ VARCHAR(100) │ NOT NULL                              │
│ last_name     │ VARCHAR(100) │ NOT NULL                              │
│ role          │ ENUM         │ NOT NULL, DEFAULT 'EMPLOYEE'          │
│ points_balance│ INT          │ NOT NULL, DEFAULT 0, CHECK >= 0       │
│ is_active     │ BOOLEAN      │ NOT NULL, DEFAULT TRUE                │
│ created_at    │ TIMESTAMP    │ DEFAULT CURRENT_TIMESTAMP             │
│ updated_at    │ TIMESTAMP    │ DEFAULT ... ON UPDATE                 │
└───────────────┴──────────────┴───────────────────────────────────────┘

INDEXES:
  - idx_users_email (email) - for login lookups
  - idx_users_role (role) - for admin queries
```

---

## Acceptance Criteria

```gherkin
Given I insert a new user
When I don't provide a role
Then the role should default to 'EMPLOYEE'

Given I insert a new user
When I don't provide points_balance
Then the balance should default to 0

Given a user with email "john@company.com" exists
When I try to insert another user with the same email
Then the insert should fail with a duplicate key error

Given I query users by email
When I run EXPLAIN on the query
Then it should use the idx_users_email index

Given I try to set points_balance to -100
When I run the UPDATE
Then it should fail due to CHECK constraint
```

---

## Your Task

### Create the Migration File

**File:** `backend/src/main/resources/db/V001__create_users_table.sql`

```sql
-- Migration: V001 - Create Users Table
-- Author: [Your Name]
-- Date: [Current Date]
-- Description: Creates the users table for authentication and profile data

CREATE TABLE users (
    -- Primary Key
    -- TODO: Define id as BIGINT with AUTO_INCREMENT
    
    -- Authentication Fields
    -- TODO: email should be VARCHAR(255), NOT NULL, UNIQUE
    -- TODO: password_hash stores bcrypt hash, VARCHAR(255), NOT NULL
    
    -- Profile Fields
    -- TODO: first_name VARCHAR(100) NOT NULL
    -- TODO: last_name VARCHAR(100) NOT NULL
    
    -- Role & Status
    -- TODO: role ENUM('ADMIN', 'EMPLOYEE') NOT NULL DEFAULT 'EMPLOYEE'
    -- TODO: is_active BOOLEAN NOT NULL DEFAULT TRUE
    
    -- Points
    -- TODO: points_balance INT NOT NULL DEFAULT 0
    -- TODO: Add CHECK constraint to ensure points_balance >= 0
    
    -- Timestamps
    -- TODO: created_at with DEFAULT CURRENT_TIMESTAMP
    -- TODO: updated_at with DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
    
    PRIMARY KEY (id)
);

-- Indexes for Performance
-- TODO: Create index on email for login queries
CREATE INDEX idx_users_email ON users(email);

-- TODO: Create index on role for admin filtering
CREATE INDEX idx_users_role ON users(role);
```

---

## Expected Result After Implementation

```sql
-- You should be able to run these queries:

-- Insert an employee (uses defaults)
INSERT INTO users (email, password_hash, first_name, last_name)
VALUES ('alice@company.com', '$2a$10$...hash...', 'Alice', 'Johnson');

-- Insert an admin
INSERT INTO users (email, password_hash, first_name, last_name, role)
VALUES ('admin@company.com', '$2a$10$...hash...', 'Admin', 'User', 'ADMIN');

-- Query by email (should use index)
SELECT * FROM users WHERE email = 'alice@company.com';

-- This should FAIL (duplicate email):
INSERT INTO users (email, password_hash, first_name, last_name)
VALUES ('alice@company.com', '$2a$10$...hash...', 'Alice', 'Duplicate');

-- This should FAIL (negative points):
UPDATE users SET points_balance = -100 WHERE id = 1;
```

---

## Connecting to Frontend Types

Compare your table to the TypeScript type from STORY-004:

```typescript
// frontend/src/types/models.ts
interface User {
  id: number;
  email: string;
  firstName: string;     // → first_name (snake_case in DB)
  lastName: string;      // → last_name
  role: 'ADMIN' | 'EMPLOYEE';
  pointsBalance: number; // → points_balance
  isActive: boolean;     // → is_active
  createdAt: string;     // → created_at (ISO date string)
}
```

Notice the naming convention difference:
- **TypeScript:** camelCase (`firstName`)
- **Database:** snake_case (`first_name`)
- **Backend will convert** between these using JPA naming strategies

---

## Verification

- [ ] Table creates without errors
- [ ] Email uniqueness constraint works (duplicate insert fails)
- [ ] Default role is 'EMPLOYEE'
- [ ] Default points_balance is 0
- [ ] CHECK constraint prevents negative points
- [ ] Indexes are created (verify with `SHOW INDEXES FROM users`)
- [ ] Timestamps auto-populate on insert
- [ ] `updated_at` auto-updates on row modification

---

## Test Your Work

```sql
-- Verify table structure
DESCRIBE users;

-- Verify indexes
SHOW INDEXES FROM users;

-- Verify constraints
-- This should fail:
INSERT INTO users (email, password_hash, first_name, last_name, points_balance)
VALUES ('test@test.com', 'hash', 'Test', 'User', -50);
```

---

## Learning Objectives

After completing this story, you should understand:
- [ ] Primary key design with AUTO_INCREMENT
- [ ] UNIQUE constraints for business rules
- [ ] ENUM types for restricted values
- [ ] CHECK constraints for data validation
- [ ] DEFAULT values for optional columns
- [ ] Index creation for query performance
- [ ] Timestamp columns with auto-update
