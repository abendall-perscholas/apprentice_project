# EPIC-002: Database Foundation

## Epic Summary
Design and implement the core database schema for the Employee Engagement Platform, including all tables, relationships, and constraints needed to support user management, rewards catalog, and order processing.

**Epic Owner:** Database Team  
**Sprint Allocation:** Sprint 5 (SQL Foundations - 3/9 - 3/12)  
**Total Story Points:** 21

---

## Curriculum Alignment

### Module Overview
| Module | Topic | Days | Date Range | Relevant Stories |
|--------|-------|------|------------|------------------|
| SQL Foundations | SQL Foundations | 4 | 3/9 - 3/12 | STORY-018 through STORY-023 |

### Sprint Mapping to SQL Lessons
| Lesson | Topic | Platform Application |
|--------|-------|---------------------|
| 304.1 | RDBMS, Data Modeling, Normalization | Schema design, 3NF analysis |
| 304.2 | SQL Language Intro | Basic queries on users/rewards |
| 304.3 | DDL and Data Integrity | CREATE TABLE, constraints |
| 304.4 | SQL Clauses | WHERE, ORDER BY on orders |
| 304.5 | Aggregate Functions | SUM points, COUNT orders |
| 304.6 | JOINs | Orders with Users, Order Items with Rewards |
| 304.7 | Subqueries and Views | Points balance verification |
| 304.8 | Stored Procedures | Points award procedure |

---

## Stories in this Epic

| Story | Title | Story Points |
|-------|-------|--------------|
| STORY-018 | Database Schema Design | 5 |
| STORY-019 | Users Table Implementation | 3 |
| STORY-020 | Rewards Table Implementation | 3 |
| STORY-021 | Orders and Order Items Tables | 5 |
| STORY-022 | Points Ledger Table | 3 |
| STORY-023 | Sample Data Seeding | 2 |

---

## Complete Schema SQL

```sql
-- ===========================================
-- Employee Engagement Platform - Full Schema
-- ===========================================

-- Drop existing tables (for clean recreation)
DROP TABLE IF EXISTS points_ledger;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS rewards;
DROP TABLE IF EXISTS users;

-- Users table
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
    
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
);

-- Rewards catalog
CREATE TABLE rewards (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description TEXT,
    point_cost INT NOT NULL CHECK (point_cost > 0),
    quantity INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    image_url VARCHAR(500),
    category VARCHAR(100),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_rewards_active (is_active),
    INDEX idx_rewards_category (category)
);

-- Orders
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total_points INT NOT NULL CHECK (total_points >= 0),
    status ENUM('PENDING', 'APPROVED', 'SHIPPED', 'DELIVERED', 'CANCELLED') 
           NOT NULL DEFAULT 'PENDING',
    shipping_address TEXT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_orders_user (user_id),
    INDEX idx_orders_status (status),
    INDEX idx_orders_created (created_at)
);

-- Order line items
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    reward_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1 CHECK (quantity > 0),
    points_each INT NOT NULL CHECK (points_each > 0),
    
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (reward_id) REFERENCES rewards(id) ON DELETE RESTRICT,
    INDEX idx_order_items_order (order_id)
);

-- Points transaction ledger
CREATE TABLE points_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points_change INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    reference_type VARCHAR(50),
    reference_id BIGINT,
    admin_user_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (admin_user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_ledger_user (user_id),
    INDEX idx_ledger_created (created_at),
    INDEX idx_ledger_reference (reference_type, reference_id)
);
```
