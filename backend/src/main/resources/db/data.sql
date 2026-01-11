-- ===========================================
-- Employee Engagement Platform - Sample Data
-- ===========================================
-- Run after schema.sql to populate test data
USE employee_engagement;

-- ===========================================
-- USERS - Admin accounts
-- ===========================================
-- Password: "admin123" (BCrypt hashed)
INSERT INTO
    users (
        email,
        password_hash,
        first_name,
        last_name,
        role,
        points_balance,
        is_active
    )
VALUES
    (
        'admin@company.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.HfG1G1VKFqFLBfHhT6',
        'System',
        'Administrator',
        'ADMIN',
        0,
        TRUE
    ),
    (
        'hr.admin@company.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.HfG1G1VKFqFLBfHhT6',
        'Sarah',
        'Johnson',
        'ADMIN',
        0,
        TRUE
    );

-- ===========================================
-- USERS - Employee accounts
-- ===========================================
-- Password: "password123" (BCrypt hashed)
INSERT INTO
    users (
        email,
        password_hash,
        first_name,
        last_name,
        role,
        points_balance,
        is_active
    )
VALUES
    (
        'john.doe@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'John',
        'Doe',
        'EMPLOYEE',
        1500,
        TRUE
    ),
    (
        'jane.smith@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Jane',
        'Smith',
        'EMPLOYEE',
        2500,
        TRUE
    ),
    (
        'bob.wilson@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Bob',
        'Wilson',
        'EMPLOYEE',
        750,
        TRUE
    ),
    (
        'alice.brown@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Alice',
        'Brown',
        'EMPLOYEE',
        3200,
        TRUE
    ),
    (
        'charlie.davis@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Charlie',
        'Davis',
        'EMPLOYEE',
        0,
        TRUE
    ),
    (
        'diana.evans@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Diana',
        'Evans',
        'EMPLOYEE',
        1800,
        TRUE
    ),
    (
        'edward.garcia@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Edward',
        'Garcia',
        'EMPLOYEE',
        4500,
        TRUE
    ),
    (
        'fiona.harris@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Fiona',
        'Harris',
        'EMPLOYEE',
        950,
        TRUE
    ),
    (
        'george.jackson@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'George',
        'Jackson',
        'EMPLOYEE',
        2100,
        TRUE
    ),
    (
        'hannah.kim@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Hannah',
        'Kim',
        'EMPLOYEE',
        1350,
        TRUE
    ),
    (
        'inactive.user@company.com',
        '$2a$10$eACCYoNOHEqXve8aIWT8Nui5FPXFBwDMGk3.xC/dSM9K4.VPGq4hu',
        'Inactive',
        'User',
        'EMPLOYEE',
        500,
        FALSE
    );

-- ===========================================
-- REWARDS - Gift Cards
-- ===========================================
INSERT INTO
    rewards (
        name,
        description,
        point_cost,
        quantity,
        image_url,
        category,
        is_active
    )
VALUES
    (
        'Amazon Gift Card $10',
        'Digital gift card delivered via email within 24 hours',
        1000,
        100,
        '/images/rewards/amazon-10.png',
        'Gift Cards',
        TRUE
    ),
    (
        'Amazon Gift Card $25',
        'Digital gift card delivered via email within 24 hours',
        2500,
        75,
        '/images/rewards/amazon-25.png',
        'Gift Cards',
        TRUE
    ),
    (
        'Amazon Gift Card $50',
        'Digital gift card delivered via email within 24 hours',
        5000,
        50,
        '/images/rewards/amazon-50.png',
        'Gift Cards',
        TRUE
    ),
    (
        'Starbucks Gift Card $15',
        'Physical card shipped to your address',
        1500,
        60,
        '/images/rewards/starbucks-15.png',
        'Gift Cards',
        TRUE
    ),
    (
        'Target Gift Card $25',
        'Digital or physical card available',
        2500,
        40,
        '/images/rewards/target-25.png',
        'Gift Cards',
        TRUE
    );

-- ===========================================
-- REWARDS - Electronics
-- ===========================================
INSERT INTO
    rewards (
        name,
        description,
        point_cost,
        quantity,
        image_url,
        category,
        is_active
    )
VALUES
    (
        'Wireless Earbuds',
        'Bluetooth 5.0 earbuds with charging case',
        8000,
        25,
        '/images/rewards/earbuds.png',
        'Electronics',
        TRUE
    ),
    (
        'Portable Charger 10000mAh',
        'Slim power bank with dual USB ports',
        3500,
        40,
        '/images/rewards/powerbank.png',
        'Electronics',
        TRUE
    ),
    (
        'Smart Watch Fitness Tracker',
        'Heart rate, steps, and sleep tracking',
        12000,
        15,
        '/images/rewards/smartwatch.png',
        'Electronics',
        TRUE
    ),
    (
        'Bluetooth Speaker',
        'Waterproof portable speaker',
        6000,
        30,
        '/images/rewards/speaker.png',
        'Electronics',
        TRUE
    );

-- ===========================================
-- REWARDS - Company Swag
-- ===========================================
INSERT INTO
    rewards (
        name,
        description,
        point_cost,
        quantity,
        image_url,
        category,
        is_active
    )
VALUES
    (
        'Company Branded T-Shirt',
        'Premium cotton t-shirt with company logo',
        500,
        200,
        '/images/rewards/tshirt.png',
        'Company Swag',
        TRUE
    ),
    (
        'Company Hoodie',
        'Comfortable hoodie with embroidered logo',
        1500,
        100,
        '/images/rewards/hoodie.png',
        'Company Swag',
        TRUE
    ),
    (
        'Company Water Bottle',
        'Stainless steel insulated bottle 24oz',
        800,
        150,
        '/images/rewards/bottle.png',
        'Company Swag',
        TRUE
    ),
    (
        'Company Backpack',
        'Laptop backpack with company branding',
        2500,
        50,
        '/images/rewards/backpack.png',
        'Company Swag',
        TRUE
    );

-- ===========================================
-- REWARDS - Experiences
-- ===========================================
INSERT INTO
    rewards (
        name,
        description,
        point_cost,
        quantity,
        image_url,
        category,
        is_active
    )
VALUES
    (
        'Extra PTO Day',
        'One additional paid day off',
        10000,
        20,
        '/images/rewards/pto.png',
        'Experiences',
        TRUE
    ),
    (
        'Team Lunch Voucher',
        '$50 voucher for team lunch',
        5000,
        30,
        '/images/rewards/lunch.png',
        'Experiences',
        TRUE
    ),
    (
        'Movie Tickets (2)',
        'Two tickets to any standard showing',
        2000,
        50,
        '/images/rewards/movies.png',
        'Experiences',
        TRUE
    );

-- ===========================================
-- REWARDS - Inactive/Out of Stock
-- ===========================================
INSERT INTO
    rewards (
        name,
        description,
        point_cost,
        quantity,
        image_url,
        category,
        is_active
    )
VALUES
    (
        'Limited Edition Mug',
        'Collectors item - no longer available',
        1000,
        0,
        '/images/rewards/mug.png',
        'Company Swag',
        FALSE
    ),
    (
        'Summer Concert Tickets',
        'Season ended',
        15000,
        0,
        '/images/rewards/concert.png',
        'Experiences',
        FALSE
    );

-- ===========================================
-- ORDERS - Various Statuses
-- ===========================================
-- John Doe's orders
INSERT INTO
    orders (
        user_id,
        total_points,
        status,
        shipping_address,
        created_at
    )
VALUES
    (
        3,
        2500,
        'DELIVERED',
        '123 Main St, Anytown, ST 12345',
        DATE_SUB (NOW (), INTERVAL 30 DAY)
    ),
    (
        3,
        1500,
        'SHIPPED',
        '123 Main St, Anytown, ST 12345',
        DATE_SUB (NOW (), INTERVAL 7 DAY)
    ),
    (
        3,
        500,
        'PENDING',
        '123 Main St, Anytown, ST 12345',
        DATE_SUB (NOW (), INTERVAL 1 DAY)
    );

-- Jane Smith's orders
INSERT INTO
    orders (
        user_id,
        total_points,
        status,
        shipping_address,
        created_at
    )
VALUES
    (
        4,
        5000,
        'DELIVERED',
        '456 Oak Ave, Somewhere, ST 67890',
        DATE_SUB (NOW (), INTERVAL 45 DAY)
    ),
    (
        4,
        3500,
        'APPROVED',
        '456 Oak Ave, Somewhere, ST 67890',
        DATE_SUB (NOW (), INTERVAL 3 DAY)
    );

-- Alice Brown's orders
INSERT INTO
    orders (
        user_id,
        total_points,
        status,
        shipping_address,
        created_at
    )
VALUES
    (
        6,
        8000,
        'DELIVERED',
        '789 Pine Rd, Elsewhere, ST 11111',
        DATE_SUB (NOW (), INTERVAL 60 DAY)
    ),
    (
        6,
        2000,
        'CANCELLED',
        '789 Pine Rd, Elsewhere, ST 11111',
        DATE_SUB (NOW (), INTERVAL 15 DAY)
    );

-- Edward Garcia's orders (big spender)
INSERT INTO
    orders (
        user_id,
        total_points,
        status,
        shipping_address,
        created_at
    )
VALUES
    (
        9,
        12000,
        'DELIVERED',
        '321 Elm St, Nowhere, ST 22222',
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        9,
        5000,
        'DELIVERED',
        '321 Elm St, Nowhere, ST 22222',
        DATE_SUB (NOW (), INTERVAL 20 DAY)
    ),
    (
        9,
        2500,
        'PENDING',
        '321 Elm St, Nowhere, ST 22222',
        NOW ()
    );

-- ===========================================
-- ORDER_ITEMS
-- ===========================================
-- Order 1: John - Amazon $25
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (1, 2, 1, 2500);

-- Order 2: John - Hoodie
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (2, 12, 1, 1500);

-- Order 3: John - T-Shirt
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (3, 11, 1, 500);

-- Order 4: Jane - Amazon $50
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (4, 3, 1, 5000);

-- Order 5: Jane - Portable Charger
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (5, 7, 1, 3500);

-- Order 6: Alice - Wireless Earbuds
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (6, 6, 1, 8000);

-- Order 7: Alice - Movie Tickets (cancelled)
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (7, 17, 1, 2000);

-- Order 8: Edward - Smart Watch
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (8, 8, 1, 12000);

-- Order 9: Edward - Team Lunch
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (9, 16, 1, 5000);

-- Order 10: Edward - Amazon $25
INSERT INTO
    order_items (order_id, reward_id, quantity, points_each)
VALUES
    (10, 2, 1, 2500);

-- ===========================================
-- POINTS_LEDGER - Transaction History
-- ===========================================
-- Initial awards (simulating Q1 distribution)
INSERT INTO
    points_ledger (
        user_id,
        points_change,
        reason,
        reference_type,
        admin_user_id,
        created_at
    )
VALUES
    (
        3,
        2000,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        4,
        3000,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        5,
        1000,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        6,
        4000,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        7,
        500,
        'Welcome Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 60 DAY)
    ),
    (
        8,
        2500,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        9,
        10000,
        'Annual Excellence Award',
        'AWARD',
        2,
        DATE_SUB (NOW (), INTERVAL 100 DAY)
    ),
    (
        10,
        1500,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        11,
        2500,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        12,
        1500,
        'Q1 Performance Bonus',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    );

-- Redemptions (negative values for orders)
INSERT INTO
    points_ledger (
        user_id,
        points_change,
        reason,
        reference_type,
        reference_id,
        created_at
    )
VALUES
    (
        3,
        -2500,
        'Order redemption',
        'ORDER',
        1,
        DATE_SUB (NOW (), INTERVAL 30 DAY)
    ),
    (
        3,
        -1500,
        'Order redemption',
        'ORDER',
        2,
        DATE_SUB (NOW (), INTERVAL 7 DAY)
    ),
    (
        4,
        -5000,
        'Order redemption',
        'ORDER',
        4,
        DATE_SUB (NOW (), INTERVAL 45 DAY)
    ),
    (
        6,
        -8000,
        'Order redemption',
        'ORDER',
        6,
        DATE_SUB (NOW (), INTERVAL 60 DAY)
    ),
    (
        9,
        -12000,
        'Order redemption',
        'ORDER',
        8,
        DATE_SUB (NOW (), INTERVAL 90 DAY)
    ),
    (
        9,
        -5000,
        'Order redemption',
        'ORDER',
        9,
        DATE_SUB (NOW (), INTERVAL 20 DAY)
    );

-- Refund for cancelled order
INSERT INTO
    points_ledger (
        user_id,
        points_change,
        reason,
        reference_type,
        reference_id,
        admin_user_id,
        created_at
    )
VALUES
    (
        6,
        2000,
        'Order cancellation refund',
        'ORDER',
        7,
        1,
        DATE_SUB (NOW (), INTERVAL 14 DAY)
    );

-- Additional awards
INSERT INTO
    points_ledger (
        user_id,
        points_change,
        reason,
        reference_type,
        admin_user_id,
        created_at
    )
VALUES
    (
        3,
        2500,
        'Project completion bonus',
        'AWARD',
        2,
        DATE_SUB (NOW (), INTERVAL 14 DAY)
    ),
    (
        4,
        5000,
        'Employee of the Month',
        'AWARD',
        2,
        DATE_SUB (NOW (), INTERVAL 20 DAY)
    ),
    (
        6,
        5200,
        'Innovation Award',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 10 DAY)
    ),
    (
        9,
        14000,
        'Leadership Recognition',
        'AWARD',
        2,
        DATE_SUB (NOW (), INTERVAL 5 DAY)
    ),
    (
        11,
        750,
        'Peer Recognition',
        'AWARD',
        1,
        DATE_SUB (NOW (), INTERVAL 3 DAY)
    );

-- ===========================================
-- VERIFICATION QUERIES
-- ===========================================
-- Run these to verify data integrity
-- Check user counts
SELECT
    role,
    COUNT(*) as count,
    SUM(points_balance) as total_points
FROM
    users
GROUP BY
    role;

-- Check reward inventory
SELECT
    category,
    COUNT(*) as items,
    SUM(quantity) as total_stock,
    AVG(point_cost) as avg_cost
FROM
    rewards
WHERE
    is_active = TRUE
GROUP BY
    category;

-- Check order status distribution
SELECT
    status,
    COUNT(*) as count,
    SUM(total_points) as total_points
FROM
    orders
GROUP BY
    status;

-- Verify points balance matches ledger
SELECT
    u.id,
    u.email,
    u.points_balance as stored_balance,
    COALESCE(SUM(pl.points_change), 0) as calculated_balance,
    u.points_balance - COALESCE(SUM(pl.points_change), 0) as discrepancy
FROM
    users u
    LEFT JOIN points_ledger pl ON u.id = pl.user_id
WHERE
    u.role = 'EMPLOYEE'
GROUP BY
    u.id,
    u.email,
    u.points_balance
HAVING
    discrepancy != 0;