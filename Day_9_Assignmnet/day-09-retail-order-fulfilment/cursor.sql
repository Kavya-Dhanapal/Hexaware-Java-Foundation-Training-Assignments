-- ============================================================================
-- Day 9 Assignment - Set 1: Retail Order Fulfilment (MySQL 8.4 LTS)
-- File: cursor.sql
-- Purpose:
--   Task 4: Cursor-based procedure with a NOT FOUND handler that loops through
--           orders pending for > 3 days and inserts a follow-up row, followed
--           by its clean set-based equivalent.
-- ============================================================================

USE fulfilment_day9;

-- ============================================================================
-- PART A: Cursor-Based Procedure with DECLARE CONTINUE HANDLER FOR NOT FOUND
-- ============================================================================
DROP PROCEDURE IF EXISTS sp_log_pending_followups_cursor;

DELIMITER //
CREATE PROCEDURE sp_log_pending_followups_cursor()
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_order_id INT;
    DECLARE v_customer_name VARCHAR(100);
    DECLARE v_order_date DATE;

    -- 1. Declare cursor for orders pending more than 3 days
    DECLARE cur_overdue_orders CURSOR FOR
        SELECT order_id, customer_name, order_date
        FROM orders
        WHERE order_status = 'PENDING'
          AND order_date < DATE_SUB(CURDATE(), INTERVAL 3 DAY);

    -- 2. Declare NOT FOUND handler to stop loop cleanly at end of result set
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    OPEN cur_overdue_orders;

    read_loop: LOOP
        FETCH cur_overdue_orders INTO v_order_id, v_customer_name, v_order_date;

        IF v_done = 1 THEN
            LEAVE read_loop;
        END IF;

        -- Insert a follow-up row for each overdue pending order
        INSERT INTO order_followups (order_id, customer_name, followup_note)
        VALUES (
            v_order_id,
            v_customer_name,
            CONCAT('Cursor Follow-up: Order placed on ', v_order_date, ' has been PENDING for > 3 days.')
        );
    END LOOP;

    CLOSE cur_overdue_orders;
END //
DELIMITER ;

-- Run the cursor procedure and inspect inserted rows
CALL sp_log_pending_followups_cursor();
SELECT * FROM order_followups;


-- ============================================================================
-- PART B: Set-Based Rewrite (Single INSERT ... SELECT Statement)
-- Purpose: Does the exact same work in one bulk SQL statement without loops.
-- ============================================================================

-- Clear table first so we can verify the set-based output cleanly
TRUNCATE TABLE order_followups;

INSERT INTO order_followups (order_id, customer_name, followup_note)
SELECT
    o.order_id,
    o.customer_name,
    CONCAT('Set-Based Follow-up: Order placed on ', o.order_date, ' has been PENDING for > 3 days.')
FROM orders o
WHERE o.order_status = 'PENDING'
  AND o.order_date < DATE_SUB(CURDATE(), INTERVAL 3 DAY);

-- Verify set-based results
SELECT * FROM order_followups;
