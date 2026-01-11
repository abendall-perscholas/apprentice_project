-- ===========================================
-- Employee Engagement Platform - Full Schema
-- ===========================================
-- Generated for Module 304 - SQL Foundations
-- MySQL 8.x Compatible
-- Create database
CREATE DATABASE IF NOT EXISTS employee_engagement;

USE employee_engagement;

-- Drop existing tables (for clean recreation)
DROP TABLE IF EXISTS points_ledger;

DROP TABLE IF EXISTS order_items;

DROP TABLE IF EXISTS orders;

DROP TABLE IF EXISTS rewards;

DROP TABLE IF EXISTS users;

-- ===========================================
-- USERS TABLE
-- ===========================================
-- Stores both admins and employees
-- Role determines access level in the application
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role ENUM ('ADMIN', 'EMPLOYEE') NOT NULL DEFAULT 'EMPLOYEE',
    points_balance INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Constraints
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_points_non_negative CHECK (points_balance >= 0),
    -- Indexes
    INDEX idx_users_email (email),
    INDEX idx_users_role (role),
    INDEX idx_users_active (is_active)
);

-- ===========================================
-- REWARDS TABLE
-- ===========================================
-- Catalog of items employees can redeem with points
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
    CONSTRAINT chk_quantity_non_negative CHECK (quantity >= 0),
    -- Indexes
    INDEX idx_rewards_active (is_active),
    INDEX idx_rewards_category (category),
    INDEX idx_rewards_cost (point_cost)
);

-- ===========================================
-- ORDERS TABLE
-- ===========================================
-- Records of point redemptions by employees
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    total_points INT NOT NULL,
    status ENUM (
        'PENDING',
        'APPROVED',
        'SHIPPED',
        'DELIVERED',
        'CANCELLED'
    ) NOT NULL DEFAULT 'PENDING',
    shipping_address TEXT,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Constraints
    CONSTRAINT chk_total_non_negative CHECK (total_points >= 0),
    -- Foreign Keys
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    -- Indexes
    INDEX idx_orders_user (user_id),
    INDEX idx_orders_status (status),
    INDEX idx_orders_created (created_at)
);

-- ===========================================
-- ORDER_ITEMS TABLE
-- ===========================================
-- Line items within an order
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    reward_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    points_each INT NOT NULL,
    -- Constraints
    CONSTRAINT chk_item_quantity_positive CHECK (quantity > 0),
    CONSTRAINT chk_points_each_positive CHECK (points_each > 0),
    -- Foreign Keys
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_items_reward FOREIGN KEY (reward_id) REFERENCES rewards (id) ON DELETE RESTRICT,
    -- Indexes
    INDEX idx_order_items_order (order_id),
    INDEX idx_order_items_reward (reward_id)
);

-- ===========================================
-- POINTS_LEDGER TABLE
-- ===========================================
-- Audit trail for all points transactions
CREATE TABLE points_ledger (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    points_change INT NOT NULL,
    reason VARCHAR(255) NOT NULL,
    reference_type VARCHAR(50), -- 'ORDER', 'AWARD', 'ADJUSTMENT'
    reference_id BIGINT, -- ID of related record
    admin_user_id BIGINT, -- Admin who performed action (if applicable)
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    -- Foreign Keys
    CONSTRAINT fk_ledger_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE RESTRICT,
    CONSTRAINT fk_ledger_admin FOREIGN KEY (admin_user_id) REFERENCES users (id) ON DELETE SET NULL,
    -- Indexes
    INDEX idx_ledger_user (user_id),
    INDEX idx_ledger_created (created_at),
    INDEX idx_ledger_reference (reference_type, reference_id)
);

-- ===========================================
-- VIEWS
-- ===========================================
-- Employee Dashboard View
CREATE
OR REPLACE VIEW vw_employee_dashboard AS
SELECT
    u.id AS user_id,
    u.first_name,
    u.last_name,
    u.email,
    u.points_balance,
    COUNT(DISTINCT o.id) AS total_orders,
    COALESCE(
        SUM(
            CASE
                WHEN o.status != 'CANCELLED' THEN o.total_points
                ELSE 0
            END
        ),
        0
    ) AS total_points_redeemed,
    MAX(o.created_at) AS last_order_date
FROM
    users u
    LEFT JOIN orders o ON u.id = o.user_id
WHERE
    u.role = 'EMPLOYEE'
    AND u.is_active = TRUE
GROUP BY
    u.id,
    u.first_name,
    u.last_name,
    u.email,
    u.points_balance;

-- Reward Popularity View
CREATE
OR REPLACE VIEW vw_reward_popularity AS
SELECT
    r.id AS reward_id,
    r.name,
    r.category,
    r.point_cost,
    r.quantity AS current_stock,
    r.is_active,
    COUNT(oi.id) AS times_ordered,
    COALESCE(SUM(oi.quantity), 0) AS total_units_ordered
FROM
    rewards r
    LEFT JOIN order_items oi ON r.id = oi.reward_id
    LEFT JOIN orders o ON oi.order_id = o.id
    AND o.status != 'CANCELLED'
GROUP BY
    r.id,
    r.name,
    r.category,
    r.point_cost,
    r.quantity,
    r.is_active;

-- Available Rewards View (for employees)
CREATE
OR REPLACE VIEW vw_available_rewards AS
SELECT
    id,
    name,
    description,
    point_cost,
    quantity,
    image_url,
    category
FROM
    rewards
WHERE
    is_active = TRUE
    AND quantity > 0
ORDER BY
    category,
    point_cost;

-- ===========================================
-- STORED PROCEDURES
-- ===========================================
DELIMITER / /
-- Award Points to Employee
CREATE PROCEDURE sp_award_points (
    IN p_user_id BIGINT,
    IN p_points INT,
    IN p_reason VARCHAR(255),
    IN p_admin_id BIGINT
) BEGIN DECLARE v_current_role VARCHAR(20);

-- Validate user exists and is an employee
SELECT
    role INTO v_current_role
FROM
    users
WHERE
    id = p_user_id
    AND is_active = TRUE;

IF v_current_role IS NULL THEN SIGNAL SQLSTATE '45000'
SET
    MESSAGE_TEXT = 'User not found or inactive';

END IF;

IF v_current_role != 'EMPLOYEE' THEN SIGNAL SQLSTATE '45000'
SET
    MESSAGE_TEXT = 'Can only award points to employees';

END IF;

IF p_points <= 0 THEN SIGNAL SQLSTATE '45000'
SET
    MESSAGE_TEXT = 'Points must be positive';

END IF;

-- Start transaction
START TRANSACTION;

-- Update balance
UPDATE users
SET
    points_balance = points_balance + p_points
WHERE
    id = p_user_id;

-- Record in ledger
INSERT INTO
    points_ledger (
        user_id,
        points_change,
        reason,
        reference_type,
        admin_user_id
    )
VALUES
    (
        p_user_id,
        p_points,
        p_reason,
        'AWARD',
        p_admin_id
    );

COMMIT;

-- Return result
SELECT
    u.id,
    u.first_name,
    u.last_name,
    u.points_balance AS new_balance,
    p_points AS points_awarded
FROM
    users u
WHERE
    u.id = p_user_id;

END / /
-- Cancel Order and Refund Points
CREATE PROCEDURE sp_cancel_order (
    IN p_order_id BIGINT,
    IN p_admin_id BIGINT,
    IN p_reason VARCHAR(255)
) BEGIN DECLARE v_user_id BIGINT;

DECLARE v_total_points INT;

DECLARE v_current_status VARCHAR(20);

-- Get order details
SELECT
    user_id,
    total_points,
    status INTO v_user_id,
    v_total_points,
    v_current_status
FROM
    orders
WHERE
    id = p_order_id;

IF v_user_id IS NULL THEN SIGNAL SQLSTATE '45000'
SET
    MESSAGE_TEXT = 'Order not found';

END IF;

IF v_current_status = 'CANCELLED' THEN SIGNAL SQLSTATE '45000'
SET
    MESSAGE_TEXT = 'Order is already cancelled';

END IF;

IF v_current_status = 'DELIVERED' THEN SIGNAL SQLSTATE '45000'
SET
    MESSAGE_TEXT = 'Cannot cancel delivered order';

END IF;

-- Start transaction
START TRANSACTION;

-- Update order status
UPDATE orders
SET
    status = 'CANCELLED',
    notes = CONCAT (IFNULL (notes, ''), '\nCancelled: ', p_reason)
WHERE
    id = p_order_id;

-- Refund points to user
UPDATE users
SET
    points_balance = points_balance + v_total_points
WHERE
    id = v_user_id;

-- Record refund in ledger
INSERT INTO
    points_ledger (
        user_id,
        points_change,
        reason,
        reference_type,
        reference_id,
        admin_user_id
    )
VALUES
    (
        v_user_id,
        v_total_points,
        CONCAT ('Order cancellation: ', p_reason),
        'ORDER',
        p_order_id,
        p_admin_id
    );

COMMIT;

SELECT
    'Order cancelled and points refunded' AS result;

END / / DELIMITER;

-- ===========================================
-- FUNCTIONS
-- ===========================================
DELIMITER / /
-- Calculate Order Total from Items
CREATE FUNCTION fn_calculate_order_total (p_order_id BIGINT) RETURNS INT DETERMINISTIC READS SQL DATA BEGIN DECLARE v_total INT;

SELECT
    COALESCE(SUM(quantity * points_each), 0) INTO v_total
FROM
    order_items
WHERE
    order_id = p_order_id;

RETURN v_total;

END / /
-- Get User Points Balance
CREATE FUNCTION fn_get_user_balance (p_user_id BIGINT) RETURNS INT DETERMINISTIC READS SQL DATA BEGIN DECLARE v_balance INT;

SELECT
    points_balance INTO v_balance
FROM
    users
WHERE
    id = p_user_id;

RETURN COALESCE(v_balance, 0);

END / / DELIMITER;