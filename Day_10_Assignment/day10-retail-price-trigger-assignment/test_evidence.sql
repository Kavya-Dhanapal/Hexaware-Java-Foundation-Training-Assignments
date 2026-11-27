-- Day 10 Assignment: Set 1 - Test Evidence
-- Run schema.sql and triggers.sql before running these tests.
USE retail_trigger_assignment;

-- TEST 1: View starting products.
SELECT * FROM product_price ORDER BY product_id;

-- TEST 2: Single-row valid update.
-- Expected: Notebook price changes from 40.00 to 45.00.
UPDATE product_price
SET price = 45.00
WHERE product_id = 1;

-- Evidence: one audit row should show old_price 40.00 and new_price 45.00.
SELECT * FROM price_audit ORDER BY audit_id;

-- TEST 3: Multi-row valid update.
-- Expected: Pen and Pencil Box prices both increase by 2.00.
-- The trigger runs once for each affected row, so two audit rows are added.
UPDATE product_price
SET price = price + 2.00
WHERE product_id IN (2, 5);

-- Evidence: check the updated products and audit history.
SELECT * FROM product_price
WHERE product_id IN (2, 5)
ORDER BY product_id;

SELECT * FROM price_audit ORDER BY audit_id;

-- TEST 4: Invalid single-row update (negative test).
-- Run this statement separately.
-- Expected: MySQL returns error 1644 with the message:
-- "Selling price cannot be lower than cost price".
-- The product price must remain unchanged.
-- UPDATE product_price SET price = 20.00 WHERE product_id = 1;

-- Verify after attempting the invalid update:
SELECT * FROM product_price WHERE product_id = 1;

-- TEST 5: Invalid multi-row update (negative test).
-- Run this statement separately.
-- Product 2 would become 1.00, which is below its cost of 5.00.
-- Expected: the statement fails. With InnoDB, changes made by this
-- failed UPDATE statement are rolled back; neither row is updated
-- by this statement and no audit rows are added for it.
-- UPDATE product_price
-- SET price = CASE
--     WHEN product_id = 2 THEN 1.00
--     WHEN product_id = 5 THEN 70.00
-- END
-- WHERE product_id IN (2, 5);

-- TEST 6: List triggers in this database using information_schema.
SELECT
    TRIGGER_NAME,
    EVENT_MANIPULATION,
    EVENT_OBJECT_TABLE,
    ACTION_TIMING
FROM information_schema.TRIGGERS
WHERE TRIGGER_SCHEMA = 'retail_trigger_assignment'
ORDER BY TRIGGER_NAME;

-- Final evidence: current products and complete audit history.
SELECT * FROM product_price ORDER BY product_id;
SELECT * FROM price_audit ORDER BY audit_id;
