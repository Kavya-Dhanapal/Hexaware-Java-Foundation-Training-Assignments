-- ============================================================================
-- Day 9 Assignment - Set 1: Retail Order Fulfilment (MySQL 8.4 LTS)
-- File: procedures.sql
-- Purpose:
--   Task 2: sp_place_order with IN & OUT parameters, stock validation,
--           transaction, and DECLARE ... HANDLER for rollback.
--   Task 3: Stored function fn_order_total_with_tax used inside a SELECT.
--   Task 5: Raise a business error with SIGNAL SQLSTATE '45000'.
-- ============================================================================

USE fulfilment_day9;

-- ============================================================================
-- TASK 3: Stored Function fn_order_total_with_tax
-- Takes an order_id and tax rate (e.g., 18.00 for 18%), returns total + tax.
-- ============================================================================
DROP FUNCTION IF EXISTS fn_order_total_with_tax;

DELIMITER //
CREATE FUNCTION fn_order_total_with_tax(
    p_order_id INT,
    p_tax_percent DECIMAL(5, 2)
)
RETURNS DECIMAL(10, 2)
DETERMINISTIC
READS SQL DATA
BEGIN
    DECLARE v_subtotal DECIMAL(10, 2) DEFAULT 0.00;
    DECLARE v_grand_total DECIMAL(10, 2) DEFAULT 0.00;

    SELECT COALESCE(SUM(quantity * unit_price), 0.00)
    INTO v_subtotal
    FROM order_lines
    WHERE order_id = p_order_id;

    SET v_grand_total = ROUND(v_subtotal * (1 + (p_tax_percent / 100)), 2);
    RETURN v_grand_total;
END //
DELIMITER ;

-- Test fn_order_total_with_tax inside a SELECT statement (with 18% GST/tax)
SELECT
    o.order_id,
    o.customer_name,
    o.order_status,
    fn_order_total_with_tax(o.order_id, 18.00) AS total_with_18pct_tax
FROM orders o
ORDER BY o.order_id;


-- ============================================================================
-- TASKS 2 & 5: Stored Procedure sp_place_order
-- - IN parameters: p_customer_name, p_product_id, p_qty
-- - OUT parameter: p_new_order_id (returns created order_id)
-- - Validates stock and raises SIGNAL SQLSTATE '45000' on business rule error
-- - Uses DECLARE EXIT HANDLER FOR SQLEXCEPTION to ROLLBACK on any error
-- ============================================================================
DROP PROCEDURE IF EXISTS sp_place_order;

DELIMITER //
CREATE PROCEDURE sp_place_order(
    IN p_customer_name VARCHAR(100),
    IN p_product_id INT,
    IN p_qty INT,
    OUT p_new_order_id INT
)
BEGIN
    DECLARE v_stock INT;
    DECLARE v_price DECIMAL(10, 2);

    -- Automatic rollback handler if any SQL exception or SIGNAL occurs
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        SET p_new_order_id = NULL;
        RESIGNAL; -- Re-throws the error so the caller sees the exact message!
    END;

    -- Validate quantity > 0 using SIGNAL SQLSTATE '45000'
    IF p_qty IS NULL OR p_qty <= 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Business Error: Order quantity must be greater than zero.';
    END IF;

    START TRANSACTION;

    -- Lock product row and check stock
    SELECT stock_qty, selling_price
    INTO v_stock, v_price
    FROM products
    WHERE product_id = p_product_id
    FOR UPDATE;

    IF v_stock IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Business Error: Selected product does not exist.';
    END IF;

    IF v_stock < p_qty THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Business Error: Insufficient stock to fulfil this order.';
    END IF;

    -- 1. Insert order header
    INSERT INTO orders (customer_name, order_status, order_date)
    VALUES (p_customer_name, 'PENDING', CURDATE());

    SET p_new_order_id = LAST_INSERT_ID();

    -- 2. Insert order line
    INSERT INTO order_lines (order_id, product_id, quantity, unit_price)
    VALUES (p_new_order_id, p_product_id, p_qty, v_price);

    -- 3. Deduct stock
    UPDATE products
    SET stock_qty = stock_qty - p_qty
    WHERE product_id = p_product_id;

    COMMIT;
END //
DELIMITER ;

-- Test 2A: Valid order -> Succeeds and returns OUT parameter @created_order_id
SET @created_order_id = NULL;
CALL sp_place_order('Siddharth Menon', 1, 4, @created_order_id);
SELECT @created_order_id AS generated_order_id;
SELECT * FROM orders WHERE order_id = @created_order_id;
SELECT product_id, product_name, stock_qty FROM products WHERE product_id = 1;

-- Test 2B (Task 5): Triggering SIGNAL SQLSTATE '45000' (uncomment to see caller error)
-- Trying to order 100 units of Webcam HD (stock is only 4):
-- Caller receives: ERROR 1644 (45000): Business Error: Insufficient stock to fulfil this order.
-- CALL sp_place_order('Priya Sharma', 4, 100, @created_order_id);
