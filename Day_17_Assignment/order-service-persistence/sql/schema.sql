-- Day 17 Assignment - Set 1: Order Service Persistence Layer
-- Run this script in MySQL before running OrderServiceApp.java

CREATE DATABASE IF NOT EXISTS order_service_db;
USE order_service_db;

DROP VIEW IF EXISTS vw_order_summary;
DROP PROCEDURE IF EXISTS sp_place_order;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;

-- 1. Products table (tracks available stock)
CREATE TABLE products (
    product_id INT PRIMARY KEY AUTO_INCREMENT,
    product_name VARCHAR(100) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL CHECK (stock >= 0)
);

-- 2. Orders table
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_name VARCHAR(100) NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PLACED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- 3. Seed sample products
INSERT INTO products (product_name, unit_price, stock) VALUES
('Mechanical Keyboard', 75.00, 50),
('Wireless Mouse', 35.00, 5);

-- 4. Order Summary View (Task 4)
CREATE VIEW vw_order_summary AS
SELECT
    o.order_id,
    o.customer_name,
    p.product_name,
    o.quantity,
    o.total_amount,
    o.status
FROM orders o
JOIN products p ON o.product_id = p.product_id;

-- 5. Stored Procedure with IN and OUT parameters (Task 2)
DELIMITER //

CREATE PROCEDURE sp_place_order(
    IN p_customer_name VARCHAR(100),
    IN p_product_id INT,
    IN p_quantity INT,
    OUT p_order_id INT,
    OUT p_message VARCHAR(255)
)
BEGIN
    DECLARE v_stock INT;
    DECLARE v_price DECIMAL(10, 2);

    SELECT stock, unit_price INTO v_stock, v_price
    FROM products
    WHERE product_id = p_product_id
    FOR UPDATE;

    IF v_stock IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Product not found';
    ELSEIF v_stock < p_quantity THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Insufficient stock for requested quantity';
    ELSE
        UPDATE products
        SET stock = stock - p_quantity
        WHERE product_id = p_product_id;

        INSERT INTO orders (customer_name, product_id, quantity, total_amount, status)
        VALUES (p_customer_name, p_product_id, p_quantity, v_price * p_quantity, 'PLACED');

        SET p_order_id = LAST_INSERT_ID();
        SET p_message = CONCAT('Order placed successfully. ID=', p_order_id);
    END IF;
END //

DELIMITER ;
