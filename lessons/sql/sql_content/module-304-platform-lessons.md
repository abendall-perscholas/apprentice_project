# Module 304 - SQL Foundations
## Applied Learning: Employee Engagement Platform

> **Teaching Philosophy:** Each lesson uses the Employee Engagement Platform schema to teach SQL concepts. Students learn SQL while building a real application, reinforcing that these aren't abstract exercises.

---

## Lesson 304.1 - Introduction to RDBMS, Data Modeling and Normalization

### Learning Objectives
- Understand relational database concepts
- Apply normalization rules (1NF, 2NF, 3NF)
- Design an ER diagram for the Employee Engagement Platform

### Lecture Content

#### What is an RDBMS?
A Relational Database Management System stores data in tables with relationships between them. For our Employee Engagement Platform, we need to store:
- **Users** (employees and admins)
- **Rewards** (items employees can redeem)
- **Orders** (when employees redeem points)
- **Points transactions** (audit trail)

#### Normalization Applied

**Scenario:** We're building a rewards redemption system. Let's see how normalization improves our design.

**❌ Unnormalized (0NF):**
```
| emp_id | emp_name | email | rewards_redeemed | points_spent |
|--------|----------|-------|------------------|--------------|
| 1 | John Doe | john@co.com | "Gift Card, Mug, T-Shirt" | "100, 50, 75" |
```

Problems: Repeating groups, can't query individual rewards, update anomalies

**✅ First Normal Form (1NF):** Eliminate repeating groups
```
| emp_id | emp_name | email | reward_name | points_spent |
|--------|----------|-------|-------------|--------------|
| 1 | John Doe | john@co.com | Gift Card | 100 |
| 1 | John Doe | john@co.com | Mug | 50 |
| 1 | John Doe | john@co.com | T-Shirt | 75 |
```

Problem: Employee data duplicated on every row

**✅ Second Normal Form (2NF):** Remove partial dependencies
```
users:
| emp_id | emp_name | email |
|--------|----------|-------|
| 1 | John Doe | john@co.com |

orders:
| order_id | emp_id | reward_name | points_spent |
|----------|--------|-------------|--------------|
| 101 | 1 | Gift Card | 100 |
```

Problem: reward_name doesn't depend on order_id

**✅ Third Normal Form (3NF):** Remove transitive dependencies
```
users:
| user_id | name | email |

rewards:
| reward_id | name | point_cost |

orders:
| order_id | user_id | created_at |

order_items:
| item_id | order_id | reward_id | quantity | points_each |
```

### Platform ER Diagram

```
    ┌──────────────┐          ┌──────────────┐
    │    users     │          │   rewards    │
    ├──────────────┤          ├──────────────┤
    │ PK id        │          │ PK id        │
    │    email     │          │    name      │
    │    password  │          │    point_cost│
    │    role      │          │    quantity  │
    │    points    │          └───────┬──────┘
    └───────┬──────┘                  │
            │                         │
            │ 1:N                     │ 1:N
            ▼                         ▼
    ┌──────────────┐          ┌──────────────┐
    │    orders    │          │ order_items  │
    ├──────────────┤          ├──────────────┤
    │ PK id        │◄─────────│ FK order_id  │
    │ FK user_id   │          │ FK reward_id │
    │    status    │          │    quantity  │
    │    total_pts │          └──────────────┘
    └──────────────┘
```

### Guided Lab 304.1.1 - Platform Schema Design Workshop

**Objective:** Design the Employee Engagement Platform database schema

**Instructions:**
1. Identify all entities needed for the platform
2. Determine attributes for each entity
3. Identify relationships and cardinality
4. Normalize to 3NF
5. Document primary and foreign keys

**Deliverable:** ER diagram with all tables, columns, and relationships

---

## Lesson 304.2 - Introduction to SQL Language

### Learning Objectives
- Write basic SELECT statements
- Use WHERE clauses for filtering
- Understand SQL data types

### Lecture Content

#### SQL Categories
- **DDL** (Data Definition Language): CREATE, ALTER, DROP
- **DML** (Data Manipulation Language): INSERT, UPDATE, DELETE
- **DQL** (Data Query Language): SELECT

#### Our Platform Database

First, let's create our platform database:

```sql
-- Create the database
CREATE DATABASE employee_engagement;
USE employee_engagement;
```

#### Basic SELECT Statements

```sql
-- Get all employees
SELECT * FROM users;

-- Get specific columns
SELECT first_name, last_name, email, points_balance 
FROM users;

-- Get only active employees
SELECT first_name, last_name, points_balance 
FROM users 
WHERE role = 'EMPLOYEE' AND is_active = TRUE;

-- Get all available rewards
SELECT name, point_cost, quantity 
FROM rewards 
WHERE is_active = TRUE AND quantity > 0;
```

### Guided Lab 304.2.1 - MySQL Workbench Installation

**Objective:** Install MySQL Workbench and connect to local database

**Steps:**
1. Download MySQL Workbench from mysql.com
2. Install with default settings
3. Create connection to localhost:3306
4. Test connection

### Practice Assignment 304.2.1 - Basic SELECT Queries

Using the Employee Engagement Platform database:

1. **Query 1:** Select all columns from the `users` table
2. **Query 2:** Select only `name` and `point_cost` from `rewards`
3. **Query 3:** Find all users with role 'ADMIN'
4. **Query 4:** Find all rewards in the 'Gift Cards' category
5. **Query 5:** Find all users with more than 1000 points

**Expected Output Format:**
```
Query 1:
+----+------------------+------------+-----------+----------+---------------+
| id | email            | first_name | last_name | role     | points_balance|
+----+------------------+------------+-----------+----------+---------------+
| 1  | admin@company.com| System     | Admin     | ADMIN    | 0             |
...
```

---

## Lesson 304.3 - DDL and Data Integrity

### Learning Objectives
- Write CREATE TABLE statements with constraints
- Understand and implement data integrity rules
- Use ALTER TABLE for schema modifications

### Lecture Content

#### Creating the Platform Tables

```sql
-- Users table with constraints
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'EMPLOYEE') NOT NULL DEFAULT 'EMPLOYEE',
    points_balance INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraint: points cannot be negative
    CONSTRAINT chk_points_positive CHECK (points_balance >= 0),
    
    -- Index for performance
    INDEX idx_users_email (email)
);

-- Rewards table
CREATE TABLE rewards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    point_cost INT NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    image_url VARCHAR(500),
    category VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_cost_positive CHECK (point_cost > 0),
    CONSTRAINT chk_quantity_valid CHECK (quantity >= 0)
);
```

#### Data Integrity Types

| Integrity Type | Platform Example |
|---------------|------------------|
| **Entity** | Every user has unique ID (PRIMARY KEY) |
| **Referential** | Orders reference valid users (FOREIGN KEY) |
| **Domain** | role must be 'ADMIN' or 'EMPLOYEE' (ENUM) |
| **User-Defined** | points_balance >= 0 (CHECK constraint) |

#### Foreign Keys in Action

```sql
-- Orders table with foreign key
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total_points INT NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'SHIPPED', 'DELIVERED', 'CANCELLED') 
           NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- This ensures every order belongs to a valid user
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    
    -- Cannot delete a user who has orders!
    CONSTRAINT chk_total_positive CHECK (total_points >= 0)
);
```

### Practice Assignment 304.3.1 - DDL for Platform

Write the DDL statements to create:

1. The `order_items` table with:
   - Foreign keys to `orders` and `rewards`
   - Quantity must be positive
   - points_each must be positive
   
2. The `points_ledger` table with:
   - Foreign key to `users`
   - points_change (can be positive or negative)
   - reason (NOT NULL)

---

## Lesson 304.4 - SQL Clauses

### Learning Objectives
- Use ORDER BY for sorting
- Apply LIMIT for pagination
- Combine WHERE conditions with AND/OR

### Lecture Content

#### Sorting Results

```sql
-- Rewards sorted by point cost (ascending)
SELECT name, point_cost, category
FROM rewards
WHERE is_active = TRUE
ORDER BY point_cost ASC;

-- Rewards sorted by cost (descending) - most expensive first
SELECT name, point_cost
FROM rewards
WHERE is_active = TRUE
ORDER BY point_cost DESC;

-- Multi-column sort: by category, then by cost
SELECT name, category, point_cost
FROM rewards
WHERE is_active = TRUE
ORDER BY category ASC, point_cost DESC;
```

#### Pagination for Large Results

```sql
-- First page of rewards (10 per page)
SELECT name, point_cost
FROM rewards
WHERE is_active = TRUE
ORDER BY point_cost ASC
LIMIT 10 OFFSET 0;

-- Second page
SELECT name, point_cost
FROM rewards
WHERE is_active = TRUE
ORDER BY point_cost ASC
LIMIT 10 OFFSET 10;

-- Top 5 employees by points balance
SELECT first_name, last_name, points_balance
FROM users
WHERE role = 'EMPLOYEE'
ORDER BY points_balance DESC
LIMIT 5;
```

#### Complex WHERE Conditions

```sql
-- Affordable rewards in specific categories
SELECT name, point_cost, category
FROM rewards
WHERE is_active = TRUE
  AND quantity > 0
  AND (category = 'Gift Cards' OR category = 'Electronics')
  AND point_cost <= 5000
ORDER BY point_cost;

-- Users who might be inactive (no recent points activity)
SELECT u.first_name, u.last_name, u.email
FROM users u
WHERE u.role = 'EMPLOYEE'
  AND u.is_active = TRUE
  AND u.points_balance = 0;
```

### Guided Lab 304.4.1 - ORDER BY Practice

Using the platform database:

1. List all employees sorted by last name, then first name
2. Show rewards sorted by category and then by name within each category
3. Display the 10 most recent orders
4. Find employees with points between 500 and 2000, sorted by points descending

---

## Lesson 304.5 - Aggregate Functions and Operators

### Learning Objectives
- Use COUNT, SUM, AVG, MIN, MAX
- Group results with GROUP BY
- Filter groups with HAVING

### Lecture Content

#### Platform Analytics Queries

```sql
-- Total users by role
SELECT role, COUNT(*) as user_count
FROM users
GROUP BY role;

-- Result:
-- | role     | user_count |
-- |----------|------------|
-- | ADMIN    | 2          |
-- | EMPLOYEE | 150        |

-- Points statistics
SELECT 
    COUNT(*) as total_employees,
    SUM(points_balance) as total_points_in_system,
    AVG(points_balance) as average_points,
    MIN(points_balance) as lowest_balance,
    MAX(points_balance) as highest_balance
FROM users
WHERE role = 'EMPLOYEE';

-- Orders by status
SELECT status, COUNT(*) as order_count
FROM orders
GROUP BY status
ORDER BY order_count DESC;

-- Rewards by category with availability
SELECT 
    category,
    COUNT(*) as total_items,
    SUM(quantity) as total_inventory,
    AVG(point_cost) as avg_cost
FROM rewards
WHERE is_active = TRUE
GROUP BY category
HAVING total_inventory > 0
ORDER BY total_items DESC;
```

#### Business Intelligence Queries

```sql
-- Top spenders (employees who redeemed the most points)
SELECT 
    u.first_name,
    u.last_name,
    COUNT(o.id) as order_count,
    SUM(o.total_points) as total_points_spent
FROM users u
JOIN orders o ON u.id = o.user_id
WHERE o.status != 'CANCELLED'
GROUP BY u.id, u.first_name, u.last_name
HAVING total_points_spent > 1000
ORDER BY total_points_spent DESC
LIMIT 10;

-- Monthly order trends
SELECT 
    YEAR(created_at) as year,
    MONTH(created_at) as month,
    COUNT(*) as orders,
    SUM(total_points) as points_redeemed
FROM orders
WHERE status = 'DELIVERED'
GROUP BY YEAR(created_at), MONTH(created_at)
ORDER BY year DESC, month DESC;
```

### Practice Assignment 304.5.1 - Analytics Queries

Write queries to answer these business questions:

1. How many rewards are in each category?
2. What is the total points balance across all employees?
3. Which reward categories have an average point cost over 1000?
4. How many orders has each employee placed? (Show top 5)
5. What is the most popular reward (by number of times ordered)?

---

## Lesson 304.6 - SQL JOIN Tables

### Learning Objectives
- Understand INNER, LEFT, and RIGHT JOINs
- Write multi-table queries
- Use table aliases effectively

### Lecture Content

#### Understanding JOINs with Platform Data

```
users ─────────────── orders ─────────────── order_items ─────────────── rewards
(user_id)              (user_id, order_id)    (order_id, reward_id)        (reward_id)
```

#### INNER JOIN - Orders with User Details

```sql
-- Get orders with user information
SELECT 
    o.id as order_id,
    o.status,
    o.total_points,
    o.created_at,
    u.first_name,
    u.last_name,
    u.email
FROM orders o
INNER JOIN users u ON o.user_id = u.id
ORDER BY o.created_at DESC;
```

#### Multi-Table JOIN - Full Order Details

```sql
-- Complete order information with items and rewards
SELECT 
    o.id as order_id,
    u.first_name || ' ' || u.last_name as customer_name,
    r.name as reward_name,
    oi.quantity,
    oi.points_each,
    (oi.quantity * oi.points_each) as line_total,
    o.status,
    o.created_at as order_date
FROM orders o
INNER JOIN users u ON o.user_id = u.id
INNER JOIN order_items oi ON o.id = oi.order_id
INNER JOIN rewards r ON oi.reward_id = r.id
ORDER BY o.created_at DESC, r.name;
```

#### LEFT JOIN - Users with Optional Orders

```sql
-- All employees with their order count (including those with no orders)
SELECT 
    u.first_name,
    u.last_name,
    u.points_balance,
    COUNT(o.id) as order_count
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
WHERE u.role = 'EMPLOYEE'
GROUP BY u.id, u.first_name, u.last_name, u.points_balance
ORDER BY order_count DESC;

-- Find employees who have never placed an order
SELECT 
    u.first_name,
    u.last_name,
    u.email,
    u.points_balance
FROM users u
LEFT JOIN orders o ON u.id = o.user_id
WHERE u.role = 'EMPLOYEE'
  AND o.id IS NULL
ORDER BY u.points_balance DESC;
```

### Guided Lab 304.6.1 - Platform JOIN Queries

1. List all orders with customer name and total points
2. Show each reward with how many times it has been ordered
3. Find all employees and their most recent order date
4. Display order items with reward names and categories

---

## Lesson 304.7 - Subqueries and SQL Views

### Learning Objectives
- Write subqueries in WHERE and FROM clauses
- Create and use views for complex queries
- Understand correlated vs non-correlated subqueries

### Lecture Content

#### Subqueries for Platform Analytics

```sql
-- Employees with above-average points balance
SELECT first_name, last_name, points_balance
FROM users
WHERE role = 'EMPLOYEE'
  AND points_balance > (
      SELECT AVG(points_balance) 
      FROM users 
      WHERE role = 'EMPLOYEE'
  );

-- Rewards that have never been ordered
SELECT name, point_cost, category
FROM rewards
WHERE id NOT IN (
    SELECT DISTINCT reward_id 
    FROM order_items
);

-- Most recent order for each user (correlated subquery)
SELECT 
    u.first_name,
    u.last_name,
    o.id as latest_order_id,
    o.created_at as order_date
FROM users u
INNER JOIN orders o ON u.id = o.user_id
WHERE o.created_at = (
    SELECT MAX(o2.created_at)
    FROM orders o2
    WHERE o2.user_id = u.id
);
```

#### Creating Views for Common Queries

```sql
-- View: Employee Dashboard Data
CREATE VIEW vw_employee_dashboard AS
SELECT 
    u.id as user_id,
    u.first_name,
    u.last_name,
    u.email,
    u.points_balance,
    COUNT(DISTINCT o.id) as total_orders,
    COALESCE(SUM(o.total_points), 0) as total_points_redeemed,
    MAX(o.created_at) as last_order_date
FROM users u
LEFT JOIN orders o ON u.id = o.user_id AND o.status != 'CANCELLED'
WHERE u.role = 'EMPLOYEE' AND u.is_active = TRUE
GROUP BY u.id, u.first_name, u.last_name, u.email, u.points_balance;

-- Use the view
SELECT * FROM vw_employee_dashboard
WHERE points_balance > 500
ORDER BY total_orders DESC;

-- View: Reward Popularity Report
CREATE VIEW vw_reward_popularity AS
SELECT 
    r.id as reward_id,
    r.name,
    r.category,
    r.point_cost,
    r.quantity as current_stock,
    COUNT(oi.id) as times_ordered,
    COALESCE(SUM(oi.quantity), 0) as total_units_ordered
FROM rewards r
LEFT JOIN order_items oi ON r.id = oi.reward_id
LEFT JOIN orders o ON oi.order_id = o.id AND o.status != 'CANCELLED'
GROUP BY r.id, r.name, r.category, r.point_cost, r.quantity;
```

#### Points Balance Verification Query

```sql
-- Verify points_balance matches ledger sum (data integrity check)
SELECT 
    u.id,
    u.email,
    u.points_balance as stored_balance,
    COALESCE(SUM(pl.points_change), 0) as calculated_balance,
    u.points_balance - COALESCE(SUM(pl.points_change), 0) as discrepancy
FROM users u
LEFT JOIN points_ledger pl ON u.id = pl.user_id
WHERE u.role = 'EMPLOYEE'
GROUP BY u.id, u.email, u.points_balance
HAVING discrepancy != 0;
```

---

## Lesson 304.8 - Stored Procedures and Functions

### Learning Objectives
- Create stored procedures
- Implement stored functions
- Use transactions for data integrity

### Lecture Content

#### Stored Procedure: Award Points

```sql
DELIMITER //

CREATE PROCEDURE sp_award_points(
    IN p_user_id BIGINT,
    IN p_points INT,
    IN p_reason VARCHAR(255),
    IN p_admin_id BIGINT
)
BEGIN
    DECLARE v_current_balance INT;
    
    -- Start transaction
    START TRANSACTION;
    
    -- Get current balance
    SELECT points_balance INTO v_current_balance
    FROM users
    WHERE id = p_user_id AND role = 'EMPLOYEE'
    FOR UPDATE;
    
    IF v_current_balance IS NULL THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'User not found or not an employee';
    END IF;
    
    -- Update balance
    UPDATE users 
    SET points_balance = points_balance + p_points
    WHERE id = p_user_id;
    
    -- Record in ledger
    INSERT INTO points_ledger (user_id, points_change, reason, admin_user_id)
    VALUES (p_user_id, p_points, p_reason, p_admin_id);
    
    COMMIT;
    
    -- Return new balance
    SELECT points_balance as new_balance FROM users WHERE id = p_user_id;
END //

DELIMITER ;

-- Usage
CALL sp_award_points(5, 500, 'Q1 Performance Bonus', 1);
```

#### Stored Procedure: Process Order

```sql
DELIMITER //

CREATE PROCEDURE sp_process_order(
    IN p_user_id BIGINT,
    IN p_reward_ids TEXT,      -- Comma-separated reward IDs
    IN p_quantities TEXT,       -- Comma-separated quantities
    OUT p_order_id BIGINT
)
BEGIN
    DECLARE v_total_points INT DEFAULT 0;
    DECLARE v_user_balance INT;
    DECLARE v_i INT DEFAULT 1;
    DECLARE v_reward_id BIGINT;
    DECLARE v_quantity INT;
    DECLARE v_point_cost INT;
    DECLARE v_available INT;
    
    -- Start transaction
    START TRANSACTION;
    
    -- Check user balance
    SELECT points_balance INTO v_user_balance
    FROM users WHERE id = p_user_id FOR UPDATE;
    
    -- Create order (we'll update total_points after calculating)
    INSERT INTO orders (user_id, total_points, status)
    VALUES (p_user_id, 0, 'PENDING');
    
    SET p_order_id = LAST_INSERT_ID();
    
    -- Process each item (simplified - real implementation would parse the lists)
    -- This is conceptual; actual implementation would use a cursor or temp table
    
    -- Update order total
    UPDATE orders SET total_points = v_total_points WHERE id = p_order_id;
    
    -- Check sufficient balance
    IF v_user_balance < v_total_points THEN
        ROLLBACK;
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Insufficient points balance';
    END IF;
    
    -- Deduct points
    UPDATE users SET points_balance = points_balance - v_total_points
    WHERE id = p_user_id;
    
    -- Record in ledger
    INSERT INTO points_ledger (user_id, points_change, reason, reference_type, reference_id)
    VALUES (p_user_id, -v_total_points, 'Order redemption', 'ORDER', p_order_id);
    
    COMMIT;
END //

DELIMITER ;
```

#### Stored Function: Calculate Order Total

```sql
DELIMITER //

CREATE FUNCTION fn_calculate_order_total(p_order_id BIGINT)
RETURNS INT
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE v_total INT;
    
    SELECT COALESCE(SUM(quantity * points_each), 0)
    INTO v_total
    FROM order_items
    WHERE order_id = p_order_id;
    
    RETURN v_total;
END //

DELIMITER ;

-- Usage
SELECT 
    id, 
    total_points,
    fn_calculate_order_total(id) as calculated_total
FROM orders;
```

---

## Module 304 Assessment

### Knowledge-Based Assessment (KBA 304)

**Questions:**
1. Explain the difference between 2NF and 3NF using the Employee Engagement Platform as an example
2. Why do we use a points_ledger table instead of just updating points_balance directly?
3. Write a query to find the top 3 most redeemed rewards by category
4. What is the purpose of the HAVING clause and how does it differ from WHERE?
5. Explain the difference between INNER JOIN and LEFT JOIN with platform examples

### Skills-Based Assessment (SBA 304)

**Task:** Given the Employee Engagement Platform schema, write SQL to:

1. Create a new table `achievements` to track employee achievements
2. Write a query showing all employees with their total points earned this year
3. Create a view showing the "Reward Leaderboard" - employees ranked by points redeemed
4. Write a stored procedure to handle order cancellation (refund points, update status)
5. Write a query to find rewards that are running low on stock (< 10 remaining)
