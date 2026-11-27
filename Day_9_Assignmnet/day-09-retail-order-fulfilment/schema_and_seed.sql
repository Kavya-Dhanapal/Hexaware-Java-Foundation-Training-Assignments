-- ============================================================================
-- Day 9 Assignment - Set 1: Retail Order Fulfilment (MySQL 8.4 LTS)
-- File: schema_and_seed.sql
-- Purpose: Beginner-friendly database schema and sample data so you can run
--          and test every view, procedure, function, and cursor locally.
-- ============================================================================

DROP DATABASE IF EXISTS fulfilment_day9;
CREATE DATABASE fulfilment_day9;
USE fulfilment_day9;

-- 1. Products table (includes sensitive cost_price & supplier_name to hide via views)
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    selling_price DECIMAL(10, 2) NOT NULL,
    cost_price DECIMAL(10, 2) NOT NULL,      -- Hidden in vw_order_summary
    supplier_name VARCHAR(100) NOT NULL,     -- Hidden in vw_order_summary
    stock_qty INT NOT NULL CHECK (stock_qty >= 0)
) ENGINE=InnoDB;

-- 2. Orders table
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    order_status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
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

-- 4. Order follow-ups table (populated by Task 4 cursor & set-based rewrite)
CREATE TABLE order_followups (
    followup_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    followup_note VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_fu_order FOREIGN KEY (order_id) REFERENCES orders(order_id)
) ENGINE=InnoDB;

-- Seed Products (some have low stock < 10 for vw_low_stock)
INSERT INTO products (product_id, product_name, selling_price, cost_price, supplier_name, stock_qty) VALUES
(1, 'Wireless Mouse', 25.00, 12.00, 'Shenzhen Tech Supplies', 35),
(2, 'Mechanical Keyboard', 80.00, 42.00, 'KeyCraft Global Ltd', 6),    -- Low stock (< 10)
(3, 'USB-C Hub', 45.00, 20.00, 'Shenzhen Tech Supplies', 25),
(4, 'Webcam HD', 60.00, 28.00, 'OpticSource Co', 4);                  -- Low stock (< 10)

-- Seed Orders (Orders 1 and 2 are PENDING for > 3 days; Order 3 is recent; Order 4 is SHIPPED)
INSERT INTO orders (order_id, customer_name, order_status, order_date) VALUES
(1, 'Ananya Rao', 'PENDING', DATE_SUB(CURDATE(), INTERVAL 5 DAY)),
(2, 'Vikram Patel', 'PENDING', DATE_SUB(CURDATE(), INTERVAL 4 DAY)),
(3, 'Neha Gupta', 'PENDING', DATE_SUB(CURDATE(), INTERVAL 1 DAY)),
(4, 'Rohan Das', 'SHIPPED', DATE_SUB(CURDATE(), INTERVAL 6 DAY));

-- Seed Order Lines
INSERT INTO order_lines (line_id, order_id, product_id, quantity, unit_price) VALUES
(1, 1, 1, 2, 25.00),
(2, 1, 3, 1, 45.00),
(3, 2, 2, 1, 80.00),
(4, 3, 4, 2, 60.00),
(5, 4, 1, 3, 25.00);
