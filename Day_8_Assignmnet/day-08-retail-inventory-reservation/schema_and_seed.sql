-- ============================================================================
-- Day 8 Assignment - Set 3: Retail Inventory Reservation (MySQL 8.4 LTS)
-- File: schema_and_seed.sql
-- Purpose: Beginner-friendly database schema and sample data so you can run
--          and test every task right away.
-- ============================================================================

DROP DATABASE IF EXISTS retail_day8;
CREATE DATABASE retail_day8;
USE retail_day8;

-- 1. Products table (InnoDB supports full ACID transactions)
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    stock_qty INT NOT NULL CHECK (stock_qty >= 0)
) ENGINE=InnoDB;

-- 2. Orders table
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    order_status VARCHAR(30) NOT NULL DEFAULT 'CONFIRMED',
    order_date DATE NOT NULL
) ENGINE=InnoDB;

-- 3. Order lines table
CREATE TABLE order_lines (
    line_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    CONSTRAINT fk_ol_order FOREIGN KEY (order_id) REFERENCES orders(order_id),
    CONSTRAINT fk_ol_product FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

-- 4. Monthly product sales table (for Tasks 3 & 4: ranking & LEAD/LAG trends)
CREATE TABLE monthly_product_sales (
    sale_id INT PRIMARY KEY AUTO_INCREMENT,
    product_id INT NOT NULL,
    sales_month DATE NOT NULL, -- Stored as first day of month, e.g., '2026-07-01'
    units_sold INT NOT NULL,
    revenue DECIMAL(12, 2) NOT NULL,
    CONSTRAINT fk_mps_product FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE=InnoDB;

-- Seed Products across two simple categories ('Electronics' and 'Home')
INSERT INTO products (product_id, product_name, category, unit_price, stock_qty) VALUES
(1, 'Wireless Mouse', 'Electronics', 25.00, 40),
(2, 'Mechanical Keyboard', 'Electronics', 80.00, 10),   -- Below Electronics avg
(3, 'USB-C Hub', 'Electronics', 45.00, 35),
(4, '27-inch Monitor', 'Electronics', 220.00, 5),      -- Below Electronics avg
(5, 'Ceramic Coffee Mug', 'Home', 15.00, 60),
(6, 'Desk Lamp', 'Home', 35.00, 12),                   -- Below Home avg
(7, 'Throw Blanket', 'Home', 40.00, 50),
(8, 'Wall Clock', 'Home', 28.00, 18);                  -- Below Home avg

-- Seed initial Orders and Order Lines
INSERT INTO orders (order_id, customer_name, order_status, order_date) VALUES
(1, 'Aarav Sharma', 'CONFIRMED', '2026-09-15');

INSERT INTO order_lines (line_id, order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 2, 25.00),
(2, 1, 5, 3, 15.00);

-- Seed 3 months of sales (July, August, September 2026) for LEAD/LAG & Top-3 Ranking
INSERT INTO monthly_product_sales (product_id, sales_month, units_sold, revenue) VALUES
-- Electronics
(1, '2026-07-01', 100, 2500.00),
(1, '2026-08-01', 120, 3000.00),
(1, '2026-09-01', 140, 3500.00),

(2, '2026-07-01', 50, 4000.00),
(2, '2026-08-01', 45, 3600.00),
(2, '2026-09-01', 60, 4800.00),

(3, '2026-07-01', 80, 3600.00),
(3, '2026-08-01', 90, 4050.00),
(3, '2026-09-01', 85, 3825.00),

(4, '2026-07-01', 15, 3300.00),
(4, '2026-08-01', 20, 4400.00),
(4, '2026-09-01', 18, 3960.00),

-- Home
(5, '2026-07-01', 150, 2250.00),
(5, '2026-08-01', 170, 2550.00),
(5, '2026-09-01', 200, 3000.00),

(6, '2026-07-01', 40, 1400.00),
(6, '2026-08-01', 55, 1925.00),
(6, '2026-09-01', 50, 1750.00),

(7, '2026-07-01', 60, 2400.00),
(7, '2026-08-01', 65, 2600.00),
(7, '2026-09-01', 75, 3000.00),

(8, '2026-07-01', 30, 840.00),
(8, '2026-08-01', 25, 700.00),
(8, '2026-09-01', 35, 980.00);
