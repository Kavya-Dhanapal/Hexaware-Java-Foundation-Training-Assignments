-- ============================================================================
-- Day 9 Assignment - Set 1: Retail Order Fulfilment (MySQL 8.4 LTS)
-- File: views.sql
-- Purpose:
--   Task 1: Create vw_order_summary (hiding cost_price & supplier_name),
--           vw_low_stock, and demonstrate an updatable view with WITH CHECK OPTION.
-- ============================================================================

USE fulfilment_day9;

-- 1A. vw_order_summary: Shows order details without exposing cost_price or supplier_name
CREATE OR REPLACE VIEW vw_order_summary AS
SELECT
    o.order_id,
    o.customer_name,
    o.order_status,
    o.order_date,
    p.product_name,
    ol.quantity,
    ol.unit_price,
    (ol.quantity * ol.unit_price) AS line_total
FROM orders o
INNER JOIN order_lines ol ON o.order_id = ol.order_id
INNER JOIN products p ON ol.product_id = p.product_id;

-- Test vw_order_summary
SELECT * FROM vw_order_summary ORDER BY order_id;


-- 1B. vw_low_stock: Lists products with stock_qty < 10 (with WITH CHECK OPTION)
-- Because this view selects from a single table without GROUP BY/DISTINCT/joins,
-- it is UPDATABLE, and WITH CHECK OPTION prevents updates that violate stock_qty < 10.
CREATE OR REPLACE VIEW vw_low_stock AS
SELECT
    product_id,
    product_name,
    selling_price,
    stock_qty
FROM products
WHERE stock_qty < 10
WITH CHECK OPTION;

-- View current low-stock products
SELECT * FROM vw_low_stock;

-- 1C. Demonstrate WITH CHECK OPTION on vw_low_stock
-- Valid update: Changing stock_qty from 6 to 8 (still < 10 -> SUCCEEDS)
UPDATE vw_low_stock
SET stock_qty = 8
WHERE product_id = 2;

SELECT * FROM vw_low_stock WHERE product_id = 2;

-- Invalid update (uncomment to test error):
-- Setting stock_qty = 25 violates the view's `WHERE stock_qty < 10` condition!
-- MySQL blocks it with: Error Code: 1369. CHECK OPTION failed 'fulfilment_day9.vw_low_stock'
-- UPDATE vw_low_stock SET stock_qty = 25 WHERE product_id = 2;
