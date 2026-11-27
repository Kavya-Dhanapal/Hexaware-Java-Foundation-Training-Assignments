-- Day 10 Assignment: Set 1 - Retail Price Change Audit
-- Run this file first.

DROP DATABASE IF EXISTS retail_trigger_assignment;
CREATE DATABASE retail_trigger_assignment;
USE retail_trigger_assignment;

-- Stores the current cost and selling price of each product.
CREATE TABLE product_price (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    cost DECIMAL(10, 2) NOT NULL,
    price DECIMAL(10, 2) NOT NULL
) ENGINE = InnoDB;

-- Stores a history of selling-price changes.
CREATE TABLE price_audit (
    audit_id INT AUTO_INCREMENT PRIMARY KEY,
    product_id INT NOT NULL,
    old_price DECIMAL(10, 2) NOT NULL,
    new_price DECIMAL(10, 2) NOT NULL,
    changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE = InnoDB;

-- Sample products. All starting prices are at or above cost.
INSERT INTO product_price (product_id, product_name, cost, price) VALUES
(1, 'Notebook', 30.00, 40.00),
(2, 'Pen',       5.00,  8.00),
(3, 'School Bag', 400.00, 550.00),
(4, 'Water Bottle', 80.00, 120.00),
(5, 'Pencil Box', 45.00, 60.00);

-- Check the sample data.
SELECT * FROM product_price;
