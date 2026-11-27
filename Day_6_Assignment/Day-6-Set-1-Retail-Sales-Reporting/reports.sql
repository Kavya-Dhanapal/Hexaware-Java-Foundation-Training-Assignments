-- DAY 6 - SET 1: RETAIL SALES REPORTING
-- Beginner-friendly solution for MySQL 8.4
-- Run this complete file in MySQL Workbench.

DROP DATABASE IF EXISTS retail_sales_db;
CREATE DATABASE retail_sales_db;
USE retail_sales_db;

-- 1. Create the tables
CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(60) NOT NULL,
    city VARCHAR(50) NOT NULL
);

CREATE TABLE products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(60) NOT NULL,
    category VARCHAR(40) NOT NULL,
    price DECIMAL(10,2) NOT NULL
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    order_date DATE NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
    item_id INT PRIMARY KEY,
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Payment is stored separately so that we can find orders without payment.
CREATE TABLE payments (
    payment_id INT PRIMARY KEY,
    order_id INT NOT NULL UNIQUE,
    payment_date DATE,
    payment_amount DECIMAL(10,2),
    FOREIGN KEY (order_id) REFERENCES orders(order_id)
);

-- 2. Insert sample customers
INSERT INTO customers VALUES
(1, 'Arun', 'Coimbatore'),
(2, 'Bala', 'Chennai'),
(3, 'Chitra', 'Coimbatore'),
(4, 'Deepak', 'Salem'),
(5, 'Ezhil', 'Chennai'),
(6, 'Farah', 'Madurai'),
(7, 'Gokul', 'Coimbatore'),
(8, 'Harini', 'Salem'),
(9, 'Irfan', 'Madurai'),
(10, 'Jaya', 'Chennai');

-- 3. Insert sample products
INSERT INTO products VALUES
(1, 'Rice Bag', 'Groceries', 800.00),
(2, 'Cooking Oil', 'Groceries', 180.00),
(3, 'Soap', 'Personal Care', 40.00),
(4, 'Shampoo', 'Personal Care', 120.00),
(5, 'Biscuits', 'Snacks', 30.00),
(6, 'Juice', 'Beverages', 50.00),
(7, 'Milk', 'Dairy', 30.00),
(8, 'Bread', 'Bakery', 40.00),
(9, 'Tea Powder', 'Beverages', 150.00),
(10, 'Toothpaste', 'Personal Care', 90.00);

-- 4. Insert sample orders
INSERT INTO orders VALUES
(101, 1, '2026-10-01'),
(102, 1, '2026-10-05'),
(103, 1, '2026-10-12'),
(104, 1, '2026-11-02'),
(105, 2, '2026-10-03'),
(106, 2, '2026-11-10'),
(107, 3, '2026-10-15'),
(108, 4, '2026-10-20'),
(109, 5, '2026-11-05'),
(110, 6, '2026-11-12'),
(111, 7, '2026-11-15'),
(112, 8, '2026-11-18');

-- 5. Insert products in each order
INSERT INTO order_items VALUES
(1, 101, 1, 1), (2, 101, 3, 2),
(3, 102, 2, 2), (4, 102, 5, 4),
(5, 103, 1, 1), (6, 103, 7, 5),
(7, 104, 4, 2), (8, 104, 10, 1),
(9, 105, 1, 1), (10, 105, 8, 2),
(11, 106, 2, 1), (12, 106, 6, 3),
(13, 107, 3, 3), (14, 107, 5, 5),
(15, 108, 9, 1), (16, 108, 7, 4),
(17, 109, 1, 2), (18, 109, 2, 1),
(19, 110, 6, 4), (20, 110, 8, 2),
(21, 111, 4, 1), (22, 111, 3, 2),
(23, 112, 5, 6), (24, 112, 7, 3);

-- 6. Insert payments. Orders 111 and 112 do not have payments.
INSERT INTO payments VALUES
(1, 101, '2026-10-01', 880.00),
(2, 102, '2026-10-05', 480.00),
(3, 103, '2026-10-12', 950.00),
(4, 104, '2026-11-02', 330.00),
(5, 105, '2026-10-03', 880.00),
(6, 106, '2026-11-10', 330.00),
(7, 107, '2026-10-15', 270.00),
(8, 108, '2026-10-20', 270.00),
(9, 109, '2026-11-05', 1780.00),
(10, 110, '2026-11-12', 280.00);

-- ---------------------------------------------------------
-- QUERY 1: Top 5 products by revenue
-- Revenue = product price multiplied by quantity sold.
-- ---------------------------------------------------------
SELECT p.product_name,
       SUM(oi.quantity * p.price) AS total_revenue
FROM products p
JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY p.product_id, p.product_name
ORDER BY total_revenue DESC
LIMIT 5;

-- ---------------------------------------------------------
-- QUERY 2: Month-wise sales
-- DATE_FORMAT displays the month in a readable format.
-- ROUND displays money with two decimal places.
-- ---------------------------------------------------------
SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS sales_month,
       ROUND(SUM(oi.quantity * p.price), 2) AS monthly_sales
FROM orders o
JOIN order_items oi ON o.order_id = oi.order_id
JOIN products p ON oi.product_id = p.product_id
GROUP BY DATE_FORMAT(o.order_date, '%Y-%m')
ORDER BY sales_month;

-- ---------------------------------------------------------
-- QUERY 3: Customers with more than three orders
-- HAVING is used because COUNT is an aggregate function.
-- ---------------------------------------------------------
SELECT c.customer_name,
       COUNT(o.order_id) AS total_orders
FROM customers c
JOIN orders o ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.customer_name
HAVING COUNT(o.order_id) > 3;

-- ---------------------------------------------------------
-- QUERY 4: Average basket value per city
-- First calculate each order total, then find the city average.
-- CONCAT and UPPER make customer-friendly output columns.
-- ---------------------------------------------------------
SELECT UPPER(c.city) AS city_name,
       ROUND(AVG(order_total), 2) AS average_basket_value
FROM (
    SELECT o.order_id, o.customer_id,
           SUM(oi.quantity * p.price) AS order_total
    FROM orders o
    JOIN order_items oi ON o.order_id = oi.order_id
    JOIN products p ON oi.product_id = p.product_id
    GROUP BY o.order_id, o.customer_id
) AS order_values
JOIN customers c ON order_values.customer_id = c.customer_id
GROUP BY c.city;

-- Example of CONCAT and UPPER for a customer-friendly name.
SELECT CONCAT(UPPER(customer_name), ' - ', city) AS customer_display
FROM customers;

-- ---------------------------------------------------------
-- QUERY 5: Orders without payment
-- LEFT JOIN keeps every order. NULL means no matching payment.
-- DATEDIFF calculates how many days ago the order was placed.
-- ---------------------------------------------------------
SELECT o.order_id,
       o.order_date,
       DATEDIFF(CURRENT_DATE, o.order_date) AS days_since_order
FROM orders o
LEFT JOIN payments p ON o.order_id = p.order_id
WHERE p.payment_id IS NULL;

-- ---------------------------------------------------------
-- QUERY 6: Customers with no orders
-- LEFT JOIN finds customers with no matching order.
-- ---------------------------------------------------------
SELECT c.customer_id, c.customer_name
FROM customers c
LEFT JOIN orders o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL;

-- ---------------------------------------------------------
-- QUERY 7: Product-category revenue share
-- Revenue share = category revenue / total revenue * 100.
-- ---------------------------------------------------------
SELECT p.category,
       ROUND(SUM(oi.quantity * p.price), 2) AS category_revenue,
       ROUND(
           SUM(oi.quantity * p.price) * 100 /
           (SELECT SUM(oi2.quantity * p2.price)
            FROM order_items oi2
            JOIN products p2 ON oi2.product_id = p2.product_id),
           2
       ) AS revenue_percentage
FROM products p
JOIN order_items oi ON p.product_id = oi.product_id
GROUP BY p.category
ORDER BY category_revenue DESC;

-- ---------------------------------------------------------
-- QUERY 8: Day with the highest sales
-- ---------------------------------------------------------
SELECT o.order_date,
       ROUND(SUM(oi.quantity * p.price), 2) AS daily_sales
FROM orders o
JOIN order_items oi ON o.order_id = oi.order_id
JOIN products p ON oi.product_id = p.product_id
GROUP BY o.order_date
ORDER BY daily_sales DESC
LIMIT 1;

-- ---------------------------------------------------------
-- NULL BEHAVIOUR: COUNT(*), COUNT(column), SUM and AVG
-- A LEFT JOIN includes orders even when no payment exists.
-- COUNT(*) counts all joined rows.
-- COUNT(payment_amount) ignores NULL values.
-- SUM and AVG also ignore NULL values.
-- ---------------------------------------------------------
SELECT COUNT(*) AS total_orders,
       COUNT(p.payment_amount) AS orders_with_payment,
       SUM(p.payment_amount) AS total_payment_amount,
       AVG(p.payment_amount) AS average_payment_amount
FROM orders o
LEFT JOIN payments p ON o.order_id = p.order_id;

-- IFNULL replaces a NULL result with 0.
SELECT IFNULL(SUM(p.payment_amount), 0) AS payment_total_or_zero
FROM orders o
LEFT JOIN payments p ON o.order_id = p.order_id;

-- COALESCE returns the first non-NULL value.
SELECT o.order_id,
       COALESCE(p.payment_amount, 0) AS payment_amount_or_zero
FROM orders o
LEFT JOIN payments p ON o.order_id = p.order_id
ORDER BY o.order_id;

-- WHERE and HAVING example:
-- WHERE filters individual orders before grouping.
-- HAVING filters groups after COUNT has been calculated.
SELECT customer_id, COUNT(*) AS total_orders
FROM orders
WHERE order_date >= '2026-10-01'
GROUP BY customer_id
HAVING COUNT(*) > 1;

-- Check the sample tables.
SELECT * FROM customers;
SELECT * FROM products;
SELECT * FROM orders;
SELECT * FROM order_items;
SELECT * FROM payments;
