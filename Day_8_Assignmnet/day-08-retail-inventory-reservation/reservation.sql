-- ============================================================================
-- Day 8 Assignment - Set 3: Retail Inventory Reservation (MySQL 8.4 LTS)
-- File: reservation.sql
-- Purpose:
--   Task 1: Transaction that decrements stock, inserts order & order lines,
--           and proves ROLLBACK when stock is insufficient (or payment fails).
-- ============================================================================

USE retail_day8;

-- Check initial stock before running transactions
SELECT product_id, product_name, stock_qty
FROM products
WHERE product_id IN (1, 2);

-- ============================================================================
-- PART A: Successful Order & Inventory Reservation (COMMIT)
-- Scenario: Customer 'Meera Nair' buys 3 units of Wireless Mouse (product_id = 1).
--           Current stock is 40, so enough stock is available.
-- ============================================================================
DROP PROCEDURE IF EXISTS place_retail_order;

DELIMITER //
CREATE PROCEDURE place_retail_order(
    IN p_customer_name VARCHAR(100),
    IN p_product_id INT,
    IN p_qty INT,
    IN p_payment_ok BOOLEAN
)
BEGIN
    DECLARE v_stock INT;
    DECLARE v_price DECIMAL(10, 2);
    DECLARE v_new_order_id INT;

    -- Start atomic transaction
    START TRANSACTION;

    -- Lock the product row so two concurrent orders cannot oversell stock
    SELECT stock_qty, unit_price
    INTO v_stock, v_price
    FROM products
    WHERE product_id = p_product_id
    FOR UPDATE;

    -- Step 1: Decrement stock if sufficient; otherwise rollback
    IF v_stock IS NULL OR v_stock < p_qty THEN
        ROLLBACK;
        SELECT CONCAT('ROLLBACK: Insufficient stock (Available: ', COALESCE(v_stock, 0), ', Requested: ', p_qty, ')') AS status_message;
    ELSE
        UPDATE products
        SET stock_qty = stock_qty - p_qty
        WHERE product_id = p_product_id;

        -- Step 2: Insert order header
        INSERT INTO orders (customer_name, order_status, order_date)
        VALUES (p_customer_name, 'CONFIRMED', CURDATE());

        SET v_new_order_id = LAST_INSERT_ID();

        -- Step 3: Insert order line
        INSERT INTO order_lines (order_id, product_id, quantity, unit_price)
        VALUES (v_new_order_id, p_product_id, p_qty, v_price);

        -- Step 4: Check payment status; release reserved stock if payment fails
        IF p_payment_ok = FALSE THEN
            ROLLBACK;
            SELECT 'ROLLBACK: Payment failed — reserved stock released and order undone.' AS status_message;
        ELSE
            COMMIT;
            SELECT CONCAT('COMMIT: Order #', v_new_order_id, ' placed and stock reserved.') AS status_message;
        END IF;
    END IF;
END //
DELIMITER ;

-- Test 1: Valid order (stock = 40, requested = 3, payment = TRUE) -> COMMITS
CALL place_retail_order('Meera Nair', 1, 3, TRUE);

-- Verify stock dropped from 40 to 37 and order was saved
SELECT product_id, product_name, stock_qty FROM products WHERE product_id = 1;
SELECT * FROM orders;
SELECT * FROM order_lines;

-- ============================================================================
-- PART B: Proof of ROLLBACK When Stock Is Insufficient
-- Scenario: Customer 'Rohan Verma' tries to buy 50 units of Mechanical Keyboard
--           (product_id = 2), which only has 10 units in stock.
-- ============================================================================
CALL place_retail_order('Rohan Verma', 2, 50, TRUE);

-- Verify stock is STILL 10 and no partial order was created
SELECT product_id, product_name, stock_qty FROM products WHERE product_id = 2;
SELECT * FROM orders;

-- ============================================================================
-- PART C: Proof of ROLLBACK When Payment Fails After Stock Decrement
-- Scenario: Customer 'Kabir Das' orders 2 Mechanical Keyboards (stock = 10),
--           stock is decremented inside the transaction, payment fails, and
--           ROLLBACK restores stock back to 10.
-- ============================================================================
CALL place_retail_order('Kabir Das', 2, 2, FALSE);

-- Verify stock is STILL 10
SELECT product_id, product_name, stock_qty FROM products WHERE product_id = 2;
